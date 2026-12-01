# Hongguo Downloader — Version 1.2 (Android Source)

ဤ Project သည် ကြော်ငြာ SDK/Analytics SDK မပါဝင်သော Android Studio Source Project ဖြစ်သည်။ APK ကို ဤနေရာတွင် compile မလုပ်ထားပါ။

## v1.2 ထည့်သွင်းထားသောအချက်များ
- `https://kylin.hainanyuyue.com/s/...` Hongguo Share Link ကို သိရှိလက်ခံသည်။
- Share စာသားထဲတွင် `《御兽修仙》` ကဲ့သို့ ခေါင်းစဉ်ပါလာလျှင် ဇာတ်ကားအမည်ကို ဖတ်ပြသည်။
- `/s/DRzGZkqzPEY/` ကဲ့သို့ Share URL path မှ ID (`DRzGZkqzPEY`) ကို ဖတ်ပြသည်။
- Android Share Sheet (`ACTION_SEND`) နှင့် link open (`ACTION_VIEW`) မှ link လက်ခံသည်။
- HTTPS public redirect ကိုသာ စစ်ဆေးပြီး အများသုံး video file တိုက်ရိုက် URL ဖြစ်ကြောင်း Content-Type/extension ဖြင့် အတည်ပြုနိုင်မှ DownloadManager ကို အသုံးပြုသည်။
- Share Page ဖြစ်ပြီး direct video file မတွေ့ပါက **Hongguo App / Browser မှာ ဖွင့်ရန်** ခလုတ်ကို ပြသသည်။
- Login cookies/token, private API, DRM/decryption သို့မဟုတ် access-control bypass မပါဝင်ပါ။

## ပေးထားသော御兽修仙 Link အတွက်
- Share URL: `https://kylin.hainanyuyue.com/s/DRzGZkqzPEY/`
- Share text တွင် `《御兽修仙》` ပါလျှင် title ကို `御兽修仙` အဖြစ် ပြမည်။
- Share URL မှ Video/Share ID ကို `DRzGZkqzPEY` အဖြစ် ပြမည်။
- Link သည် HTML/share page ဖြစ်ပါက MP4 အဖြစ် အတင်းပြောင်းသိမ်းမည်မဟုတ်ဘဲ Hongguo App သို့မဟုတ် Browser ဖြင့် ဖွင့်ပေးမည်။

## အသုံးပြုပုံ
1. Hongguo ထဲတွင် ဇာတ်ကားကိုဖွင့်ပြီး Share > Copy Link (သို့) Share ကိုနှိပ်ပါ။
2. Share Sheet မှ Hongguo Downloader ကိုရွေးပါ၊ သို့မဟုတ် Link ကို App ထဲ Paste လုပ်ပါ။
3. Link စစ်ဆေးရန် ကိုနှိပ်ပါ။
4. Public direct video file ဖြစ်ပြီး server ခွင့်ပြုပါက Downloads folder ထဲသို့ သိမ်းမည်။ မဟုတ်ပါက Hongguo App / Browser မှာ ဖွင့်ရန်ကိုနှိပ်ပါ။

## APK Build လုပ်ရန်
1. Android Studio တွင် `HongguoDownloader` folder ကိုဖွင့်ပါ။
2. Gradle Sync လုပ်ပါ။
3. Build > Build Bundle(s) / APK(s) > Build APK(s) ကိုရွေးပါ။
4. APK ကို `app/build/outputs/apk/debug/app-debug.apk` တွင် ရရှိနိုင်သည်။

မှတ်ချက် - Android SDK/Gradle build environment မရှိသဖြင့် ဤဖိုင်သည် Source Project ZIP ဖြစ်ပြီး APK အဖြစ် compile/test မလုပ်ထားပါ။ Hongguo server ပေါ်ရှိ link behavior ကိုလည်း device ပေါ်တွင် ထပ်မံစမ်းသပ်ရန် လိုအပ်သည်။

## GitHub Actions ဖြင့် APK အလိုအလျောက် Build လုပ်ရန်

ဤ Project တွင် `.github/workflows/android-apk.yml` ကို ထည့်သွင်းထားသည်။ GitHub Actions က JDK 17၊ Android SDK Platform 35 နှင့် Gradle 8.9 ကို ပြင်ဆင်ပြီး Debug APK ကို Build လုပ်ပေးမည်။ ကြော်ငြာ SDK သို့မဟုတ် Analytics SDK မထည့်ထားပါ။

### အသုံးပြုပုံ
1. GitHub တွင် Repository အသစ်တစ်ခု ဖန်တီးပါ။
2. ZIP ကိုဖြည်ပြီး အတွင်းရှိ `HongguoDownloader` folder ထဲက ဖိုင်များအားလုံးကို Repository ၏ root ထဲသို့ Upload လုပ်ပါ။ `.github/workflows/android-apk.yml` ဖိုင်လည်း ပါဝင်ကြောင်း စစ်ဆေးပါ။
3. GitHub Repository > **Actions** ကိုဖွင့်ပါ။ ပထမအကြိမ်တွင် workflow ကို Enable လုပ်ရန် လိုနိုင်သည်။
4. `Build Android APK` ကိုရွေးပြီး **Run workflow** ကိုနှိပ်ပါ။ `main` သို့မဟုတ် `master` branch သို့ Push လုပ်သည့်အခါလည်း အလိုအလျောက် Build လုပ်မည်။
5. Build အောင်မြင်ပါက workflow run ၏ အောက်ဆုံးရှိ **Artifacts** မှ `HongguoDownloader-v1.2-debug-apk` ကို Download လုပ်ပါ။
6. ZIP ကိုဖြည်ပြီး `app-debug.apk` ကို Android ဖုန်းတွင် Install လုပ်ပါ။ Unknown apps install ခွင့်ပြုရန် ဖုန်းက မေးလာပါက ကိုယ်တိုင်ခွင့်ပြုရမည်။

### Build အကြောင်း
- Output: `app/build/outputs/apk/debug/app-debug.apk`
- Build type: Debug (Android debug key ဖြင့် အလိုအလျောက် sign လုပ်ထားသည်)
- Artifact သက်တမ်း: 14 ရက်
- ဤ workflow သည် APK ကို Build လုပ်ပေးရန် စီစဉ်ထားခြင်းသာဖြစ်ပြီး GitHub ပေါ်တွင် workflow run မလုပ်မချင်း APK ထွက်လာမည်မဟုတ်ပါ။
- Release/Play Store ဖြန့်ချိရန် သီးခြား release keystore နှင့် လုံခြုံသော signing configuration လိုအပ်သည်။
