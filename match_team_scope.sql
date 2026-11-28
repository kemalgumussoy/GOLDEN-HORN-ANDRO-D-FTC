-- match_results'ı takıma özel yap.
-- iOS (yayında) için GÜVENLİ: iOS fazladan kolonu okumada yok sayar,
-- insert'te göndermez → null kalır (aşağıda 25039'a backfill ediliyor).

-- 1) team_number kolonu ekle
alter table public.match_results
  add column if not exists team_number integer;

-- 2) Mevcut (etiketsiz) maçları Golden Horn'a (25039) ata
update public.match_results
  set team_number = 25039
  where team_number is null;

-- 3) Hızlı filtre için index
create index if not exists idx_match_results_team
  on public.match_results(team_number);
