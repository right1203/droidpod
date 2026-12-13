package me.hyunseob.droidpod;

/**
 * The guard's Korean entries, which a typo would quietly turn into no
 * protection at all: every package name here is one a Korean phone carries,
 * checked against its Play Store listing. Runs in android-app/test.sh.
 */
final class SensitiveAppsTest {
    private SensitiveAppsTest() {
    }

    static void run() {
        // Exchanges, payments, cards and brokers: exact names.
        for (String pkg : new String[] {
                "com.dunamu.exchange", "com.btckorea.bithumb", "coinone.co.kr.official",
                "kr.co.gopax", "com.naverfin.payapp", "com.nhnent.payapp",
                "com.kftc.bankpay.android", "kr.co.samsungcard.mpocket", "net.ib.android.smcard",
                "com.hyundaicard.appcard", "com.lcacApp", "com.hanaskcard.paycla",
                "kvp.jjy.MispAndroid320", "com.wooriwm.txsmart", "com.wooriwm.mugsmart",
                "com.nonghyup.nhallonebank",
                // Identity and government
                "com.sktelecom.tauth", "com.kt.ktauth", "com.lguplus.smartotp",
                "com.samsung.android.samsungpass", "kr.go.mobileid", "kr.go.minwon.m"}) {
            Check.that(SensitiveApps.isSensitive(pkg), "guarded: " + pkg);
        }

        // A prefix covers the package of that name and everything below it,
        // which is how a vendor's apps ship under different names.
        Check.that(SensitiveApps.isSensitive("com.wooricard.wpay"), "guarded: com.wooricard.wpay");
        Check.that(SensitiveApps.isSensitive("com.shcard.smartpay"), "guarded: com.shcard.smartpay");
        Check.that(SensitiveApps.isSensitive("com.kiwoom.heromts"), "guarded: com.kiwoom.heromts");
        Check.that(SensitiveApps.isSensitive("com.truefriend.neosmartarenewal"),
                "guarded: com.truefriend.neosmartarenewal");
        Check.that(SensitiveApps.isSensitive("com.samsungpop.android.mpop"),
                "guarded: com.samsungpop.android.mpop");
        Check.that(SensitiveApps.isSensitive("com.miraeasset.trade"), "guarded: com.miraeasset.trade");

        // Exact matching: a lookalike of a guarded name is not guarded, and a
        // prefix does not reach a package that only starts the same way.
        Check.that(!SensitiveApps.isSensitive("com.venmoney"), "not guarded: com.venmoney");
        Check.that(!SensitiveApps.isSensitive("com.wooricards"), "not guarded: com.wooricards");

        // Apps the phone still has to reach: chat, search, and the app the
        // Sensitive App Guard's own notifications come from.
        Check.that(!SensitiveApps.isSensitive("com.kakao.talk"), "not guarded: com.kakao.talk");
        Check.that(!SensitiveApps.isSensitive("com.nhn.android.search"),
                "not guarded: com.nhn.android.search");
        Check.that(!SensitiveApps.isSensitive("me.hyunseob.droidpod"), "not guarded: droidpod itself");
    }
}
