<p align="center"><img src="art/full.png" width="124" alt="WhyTok"></p>

# WhyTok · 0.1.0 Alpha 6 · TikTok 48.3.3

Независимая модификация [MargyT 2.5.2](https://git.narez.xyz/narezany/MargyT) от xenone-beta. Оригинальный автор — @narezany.

В Alpha 6 удалены музыкальная вкладка и её плеер. В разделе [Интерфейс](WHY.md#интерфейс) можно скрывать вкладки по названию.

В Alpha 5 появились [профили WhyTok](WHY.md#профиль-whytok) с добровольной публикацией через описание TikTok, экономия батареи и оперативной памяти, точное время публикации по нажатию и перенос тем. [Пример темы Polar](tests/WhyTok-Polar.wtheme).

В репозитории хранятся изменения к базе, новые Java-классы, аватар и реестры. Для подготовки исходников в Linux или WSL нужны git, Bash и unzip.

```bash
git clone https://github.com/xenone-beta/WhyTok.git
cd WhyTok
bash prepare.sh
cd source
bash build48.sh /path/to/tiktok-48-3-3.apk
```

Если есть исходный архив от 11 декабря 2026 года, вместо автоматического получения базы выполните `bash prepare.sh /path/to/MargyT-main.zip`. Скрипт проверяет контрольную сумму этой копии архива.

[Функции, требования, инструкция для сборки и обновлений](WHY.md)

[Установка и ограничения Alpha 6](INSTALL.md). В репозиторий не входит APK TikTok.

[GPL-3.0](LICENSE) и [дополнительные условия](ADDITIONAL-TERMS.md).

