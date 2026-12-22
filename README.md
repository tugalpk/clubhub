# ClubHub

Öğrenci Kulübü Etkinlik ve Bilet Yönetim Sistemi. YTÜ Veritabanı Yönetimi dersi projesi (PostgreSQL).

**Teslim:** 3 Ocak 2027 Pazar, 21:00 · **Sunum:** 4-5 Ocak 2027, Zoom

![İlişkisel Şema Diyagramı](docs/er-diagram.png)

## Klasörler

| Klasör | İçerik | Sorumlu |
|---|---|---|
| `sql/` | Şema, örnek veri, fonksiyonlar, trigger'lar, sorgular | Database ekibi |
| `app/` | Uygulama kodu | Uygulama ekibi |
| `docs/` | ER diyagramı, rapor, ekran görüntüleri | Herkes |

## Veritabanını kurma

`sql/` içindeki dosyalar numara sırasıyla çalıştırılır:

```bash
createdb clubhub
psql -v ON_ERROR_STOP=1 -d clubhub -f sql/01_schema.sql
psql -v ON_ERROR_STOP=1 -d clubhub -f sql/02_data.sql
psql -v ON_ERROR_STOP=1 -d clubhub -f sql/03_functions.sql
psql -v ON_ERROR_STOP=1 -d clubhub -f sql/04_triggers.sql
```

`sql/05_queries.sql` arayüzün kullandığı sorguları içerir.

Bağlantı ayarları için `app/db.properties.example` dosyasını `app/db.properties` adıyla kopyalayıp kendi şifrenizi yazın. `db.properties` repoya gönderilmez.

## Çalışma kuralları

1. `main` her zaman çalışır durumda olsun. Doğrudan `main`'e push yapmayın.
2. Her iş için ayrı branch açın: `db/kontenjan-trigger`, `app/bilet-alma` gibi.
3. Pull request açın, başka bir kişi baksın, sonra birleştirin.
4. Şema 24 Aralık'tan sonra yalnızca dört kişinin onayıyla değişir.
5. Tablo ve sütun adlarında Türkçe karakter kullanmayın (`baslangic`, `sifre_hash`).
6. Uygulama ekibi yeni bir sorguya ihtiyaç duyarsa database ekibinden ister.

```bash
git switch main && git pull
git switch -c db/kontenjan-trigger
git add sql/04_triggers.sql
git commit -m "Kontenjan trigger'ı eklendi"
git push -u origin db/kontenjan-trigger
```

## Proje duyurusundaki maddeler

- [ ] 1. En az 4 tablo, her birinde en az 10 kayıt
- [ ] 2. Primary key ve foreign key
- [ ] 3. Silme kısıtı ve sayı kısıtı
- [ ] 4. Arayüzden insert, update, delete
- [ ] 5. Girilen değere göre listeleme
- [ ] 6. View
- [ ] 7. Index (arama gerçekten index'i kullanmalı, `EXPLAIN` ile gösterilecek)
- [ ] 8. Sequence
- [ ] 9. Union / intersect / except
- [ ] 10. Aggregate ve having
- [ ] 11. 3 SQL fonksiyonu, en az birinde record ve cursor
- [ ] 12. 2 trigger ve arayüzde bilgilendirme mesajı
- [ ] 13. En az 2 rol
- [ ] Rapor (PDF): ER diyagramı, tablo ekran görüntüleri, maddelerin kodları
