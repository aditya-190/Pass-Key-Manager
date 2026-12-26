# Release 6.0.1 (versionCode 49)

A small fix release after 6.0.0 (48). No new features, no UI change.

## What is fixed
- **Autofill crash:** some apps describe a login field with an empty (null) autofill hint. PassKey's autofill service
  crashed on it, so nothing was offered in that app. Null hints and null web page attributes are now skipped, when
  filling, when filling after the unlock, and when saving a login. Crashlytics, 6.0.0: 18 crashes, 3 users.
- **False alarms in Crashlytics:** a phone without a connection was reported as an error each time Remote Config could
  not be fetched (406 of 424 reports on 6.0.0). Network, throttling and "installations service unavailable" failures
  are now only a breadcrumb and the existing `remote_config_fetch` event. Server rejections, unreadable responses and a
  wrong Firebase set-up are still reported.

## Upgrade from 48
Nothing to migrate: no database, preference or key change.

## Firebase Remote Config
No new keys. Raise `latest_version_code` to 49 only once 49 is live on Play.

## Play "What's new" (500 characters max each)

**en-GB** (the default listing language)
Fixed: autofill could stop working in some apps. PassKey now fills and saves logins there too.

**hi-IN**
ठीक किया गया: कुछ ऐप्स में ऑटोफ़िल काम करना बंद कर सकता था। अब PassKey वहाँ भी लॉगिन भरता और सेव करता है।

**bn-BD**
ঠিক করা হয়েছে: কিছু অ্যাপে অটোফিল কাজ করা বন্ধ করে দিতে পারত। এখন PassKey সেখানেও লগইন পূরণ ও সেভ করে।

**mr-IN**
दुरुस्त केले: काही अ‍ॅप्समध्ये ऑटोफिल काम करणे थांबू शकत होते. आता PassKey तिथेही लॉगिन भरते आणि सेव्ह करते.

**gu**
સુધાર્યું: કેટલીક ઍપમાં ઑટોફિલ કામ કરવાનું બંધ કરી શકતું હતું. હવે PassKey ત્યાં પણ લૉગિન ભરે છે અને સાચવે છે.

**ta-IN**
சரிசெய்யப்பட்டது: சில ஆப்ஸில் தானியங்கு நிரப்பல் வேலை செய்யாமல் போகலாம். இப்போது PassKey அங்கும் உள்நுழைவுகளை நிரப்பி, சேமிக்கும்.

**te-IN**
సరిచేయబడింది: కొన్ని యాప్‌లలో ఆటోఫిల్ పనిచేయడం ఆగిపోయే అవకాశం ఉండేది. ఇప్పుడు PassKey అక్కడ కూడా లాగిన్‌లను నింపి, సేవ్ చేస్తుంది.

**ar**
تم الإصلاح: كان الملء التلقائي قد يتوقف عن العمل في بعض التطبيقات. الآن يملأ PassKey بيانات تسجيل الدخول ويحفظها هناك أيضًا.

**de-DE**
Behoben: Das automatische Ausfüllen konnte in manchen Apps ausfallen. PassKey füllt Anmeldedaten jetzt auch dort aus und speichert sie.

**es-ES**
Corregido: el autocompletado podía dejar de funcionar en algunas apps. Ahora PassKey también rellena y guarda los inicios de sesión en ellas.

**fr-FR**
Corrigé : la saisie automatique pouvait cesser de fonctionner dans certaines applis. PassKey y remplit et enregistre désormais aussi les identifiants.

**it-IT**
Corretto: la compilazione automatica poteva smettere di funzionare in alcune app. Ora PassKey compila e salva gli accessi anche lì.

**pt-BR**
Corrigido: o preenchimento automático podia parar de funcionar em alguns apps. Agora o PassKey também preenche e salva logins neles.

**ru-RU**
Исправлено: в некоторых приложениях автозаполнение могло перестать работать. Теперь PassKey заполняет и сохраняет данные для входа и там.

**ja-JP**
修正: 一部のアプリで自動入力が動作しなくなることがある問題を修正しました。これらのアプリでも、PassKey がログイン情報を入力・保存できるようになりました。

**ko-KR**
수정: 일부 앱에서 자동 완성이 작동하지 않을 수 있던 문제를 해결했습니다. 이제 PassKey가 해당 앱에서도 로그인 정보를 채우고 저장합니다.

**zh-CN**
修复：在某些应用中，自动填充可能会停止工作。现在 PassKey 在这些应用中也能填充和保存登录信息。
