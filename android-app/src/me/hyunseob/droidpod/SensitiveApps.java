package me.hyunseob.droidpod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The apps Sensitive App Guard keeps remote clients out of: their screens are
 * not read, captured or touched, they are not launched, and their
 * notifications are neither listed nor answered.
 *
 * <p>An entry is a full package name, or a prefix ending in {@code .*} that
 * covers the package of that name and everything below it. The list is a
 * safety net for well-known apps, not a guarantee: an app that is missing
 * here is not protected. Add entries in the group they belong to.
 */
final class SensitiveApps {
    private SensitiveApps() {
    }

    private static final String[] PASSWORD_MANAGERS = {
        "com.x8bit.bitwarden",
        "com.onepassword.android",
        "com.agilebits.onepassword",
        "com.lastpass.lpandroid",
        "com.dashlane",
        "keepass2android.*",
        "com.kunzisoft.keepass.*",
        "proton.android.pass",
    };

    private static final String[] AUTHENTICATORS = {
        "com.google.android.apps.authenticator2",
        "com.authy.authy",
        "com.azure.authenticator",
        "com.duosecurity.duomobile",
        "com.beemdevelopment.aegis",
        "org.fedorahosted.freeotp",
        "com.yubico.yubioath",
        "com.bitwarden.authenticator",
        "com.twofasapp",
        "com.okta.android.auth",
    };

    /**
     * Korean identity verification and government services: a PASS app per
     * carrier, Samsung Pass, the mobile ID card and 정부24. Their screens hold
     * resident registration numbers, certificates and tax papers.
     */
    private static final String[] KOREAN_IDENTITY_AND_GOVERNMENT = {
        "com.sktelecom.tauth", // PASS by SKT
        "com.kt.ktauth", // PASS by KT
        "com.lguplus.smartotp", // PASS by U+
        "com.samsung.android.samsungpass",
        "kr.go.mobileid", // 대한민국 모바일신분증
        "kr.go.minwon.m", // 정부24
    };

    private static final String[] WALLETS_PAYMENTS_BANKING = {
        // Wallets and payments
        "com.google.android.apps.walletnfcrel",
        "com.samsung.android.spay",
        "com.paypal.android.p2pmobile",
        "com.venmo",
        "com.squareup.cash",
        "com.revolut.revolut",
        "com.transferwise.android",
        "com.kakaopay.app",
        // Korean simple payments
        "com.naverfin.payapp", // 네이버페이
        "com.nhnent.payapp", // PAYCO
        "com.kftc.bankpay.android", // 뱅크페이 (제로페이)
        // Crypto
        "com.coinbase.android",
        "io.metamask",
        "com.wallet.crypto.trustapp",
        "com.binance.dev",
        // Korean exchanges
        "com.dunamu.exchange", // 업비트
        "com.btckorea.bithumb", // 빗썸
        "coinone.co.kr.official", // 코인원
        "kr.co.gopax", // 고팍스 (left Play Store; legacy installs)
        // Korean card issuers
        "kr.co.samsungcard.mpocket", // 삼성카드 (legacy; Monimo replaced it)
        "net.ib.android.smcard", // 모니모 (Samsung Card, life, fire, securities)
        "com.hyundaicard.appcard",
        "com.lcacApp", // 롯데카드 디지로카
        "com.hanaskcard.paycla", // 하나카드
        "com.wooricard.*", // 우리카드 and 우리페이
        "com.shcard.*", // 신한카드 (SOL페이)
        "kvp.jjy.MispAndroid320", // 페이북 / ISP
        // Korean securities
        "com.kiwoom.*", // 키움증권 (영웅문)
        "com.truefriend.*", // 한국투자증권
        "com.samsungpop.*", // 삼성증권
        "com.miraeasset.*", // 미래에셋증권
        "com.wooriwm.txsmart", // NH투자증권 나무
        "com.wooriwm.mugsmart", // NH투자증권 N2
        // Banks
        "viva.republica.toss",
        "com.kakaobank.channel",
        "com.kbankwith.smartbank",
        "com.kbstar.*",
        "com.kbcard.*",
        "com.shinhan.*",
        "com.wooribank.*",
        "com.hanabank.*",
        "com.ibk.*",
        "nh.smart.*",
        "com.nonghyup.nhallonebank", // NH올원뱅크
        "com.chase.*",
        "com.wf.wellsfargomobile",
        "com.infonow.bofa",
        "com.citi.citimobile",
    };

    private static final Set<String> EXACT = new HashSet<>();
    private static final List<String> PREFIXES = new ArrayList<>();

    static {
        for (String[] group : new String[][] {PASSWORD_MANAGERS, AUTHENTICATORS,
                KOREAN_IDENTITY_AND_GOVERNMENT, WALLETS_PAYMENTS_BANKING}) {
            for (String entry : group) {
                if (entry.endsWith(".*")) {
                    String stem = entry.substring(0, entry.length() - 2);
                    EXACT.add(stem);
                    PREFIXES.add(stem + ".");
                } else {
                    EXACT.add(entry);
                }
            }
        }
    }

    /** Whether pkg is on the list. Matching is exact: "com.venmo" does not cover "com.venmoney". */
    static boolean isSensitive(String pkg) {
        if (pkg == null || pkg.isEmpty()) return false;
        if (EXACT.contains(pkg)) return true;
        for (String prefix : PREFIXES) {
            if (pkg.startsWith(prefix)) return true;
        }
        return false;
    }
}
