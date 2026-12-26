<p align="center"><img src="art/full.png" width="124" alt="WhyTok"></p>

# WhyTok · 0.1.0 Alpha

Независимая модификация [MargyT 2.5.2](https://git.narez.xyz/narezany/MargyT) от xenone-beta. Оригинальный автор — @narezany.

В репозитории хранятся изменения к базе, новые Java-классы, аватар и реестры. Для подготовки исходников в Linux или WSL нужны git, Bash и unzip.

```bash
git clone https://github.com/xenone-beta/WhyTok.git
cd WhyTok
bash prepare.sh
cd source
MARGYT_ART=1 bash build.sh /path/to/tiktok-47-9-3.apk
```

Если есть исходный архив от 11 декабря 2026 года, вместо автоматического получения базы выполните `bash prepare.sh /path/to/MargyT-main.zip`. Скрипт проверяет контрольную сумму этой копии архива.

[Функции, требования, инструкция для сборки и обновлений](WHY.md) · [Роли](whytok-badges.json) · [Каталог](plugins.json)

Стадия разработки. Android-сборка и работа на устройстве ещё не проверены. APK TikTok не включён.

[GPL-3.0](LICENSE) и [дополнительные условия](ADDITIONAL-TERMS.md).
