package com.example.browser

import com.example.data.model.PhoneBrand
import com.example.data.model.PhoneOsFamily
import com.example.data.model.PhoneVersionProfile

object PhoneCatalog {

    private fun androidUa(androidVer: String, modelWithBuild: String, chromeVer: String): String =
        "Mozilla/5.0 (Linux; Android $androidVer; $modelWithBuild) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/$chromeVer Mobile Safari/537.36"

    private fun iosUa(osUnderscore: String, webkitVer: String, mobileBuild: String, safariVer: String): String =
        "Mozilla/5.0 (iPhone; CPU iPhone OS $osUnderscore like Mac OS X) AppleWebKit/$webkitVer (KHTML, like Gecko) Version/$safariVer Mobile/$mobileBuild Safari/$webkitVer"

    val profiles: List<PhoneVersionProfile> by lazy {
        listOf(
            // ==================== ANDROID 16 ====================
            PhoneVersionProfile(
                "a16_pixel9pxl", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_16, "Android 16",
                "Google Pixel 9 Pro XL", "Pixel 9 Pro XL", "BP22.250325.006", "Chrome 136",
                androidUa("16", "Pixel 9 Pro XL Build/BP22.250325.006", "136.0.7103.60")
            ),
            PhoneVersionProfile(
                "a16_pixel9", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_16, "Android 16",
                "Google Pixel 9", "Pixel 9", "BP22.250325.006", "Chrome 135",
                androidUa("16", "Pixel 9 Build/BP22.250325.006", "135.0.7049.111")
            ),
            PhoneVersionProfile(
                "a16_s25u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_16, "Android 16",
                "Samsung Galaxy S25 Ultra", "SM-S938B", "AP3A.250405.002", "Chrome 136",
                androidUa("16", "SM-S938B Build/AP3A.250405.002", "136.0.7103.60")
            ),
            PhoneVersionProfile(
                "a16_xiaomi15u", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_16, "Android 16",
                "Xiaomi 15 Ultra", "25010PN30G", "BP2A.250305.019", "Chrome 135",
                androidUa("16", "25010PN30G Build/BP2A.250305.019", "135.0.7049.100")
            ),
            PhoneVersionProfile(
                "a16_op13", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_16, "Android 16",
                "OnePlus 13", "CPH2653", "BP2A.250305.019", "Chrome 135",
                androidUa("16", "CPH2653 Build/BP2A.250305.019", "135.0.7049.111")
            ),

            // ==================== ANDROID 15 ====================
            PhoneVersionProfile(
                "a15_s25u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy S25 Ultra", "SM-S938B", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "SM-S938B Build/AP3A.240905.015.A2", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_s25p", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy S25+", "SM-S936B", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "SM-S936B Build/AP3A.240905.015.A2", "134.0.6998.108")
            ),
            PhoneVersionProfile(
                "a15_s25", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy S25", "SM-S931B", "AP3A.240905.015.A2", "Chrome 133",
                androidUa("15", "SM-S931B Build/AP3A.240905.015.A2", "133.0.6943.137")
            ),
            PhoneVersionProfile(
                "a15_s24u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy S24 Ultra", "SM-S928B", "AP3A.240905.015", "Chrome 134",
                androidUa("15", "SM-S928B Build/AP3A.240905.015", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_zfold6", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy Z Fold 6", "SM-F956B", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "SM-F956B Build/AP3A.240905.015.A2", "134.0.6998.96")
            ),
            PhoneVersionProfile(
                "a15_a55", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_15, "Android 15",
                "Samsung Galaxy A55 5G", "SM-A556B", "AP3A.240905.015.A2", "Chrome 133",
                androidUa("15", "SM-A556B Build/AP3A.240905.015.A2", "133.0.6943.121")
            ),
            PhoneVersionProfile(
                "a15_pixel9pxl", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_15, "Android 15",
                "Google Pixel 9 Pro XL", "Pixel 9 Pro XL", "AP4A.250205.002", "Chrome 134",
                androidUa("15", "Pixel 9 Pro XL Build/AP4A.250205.002", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_pixel9pf", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_15, "Android 15",
                "Google Pixel 9 Pro Fold", "Pixel 9 Pro Fold", "AP4A.250205.002", "Chrome 134",
                androidUa("15", "Pixel 9 Pro Fold Build/AP4A.250205.002", "134.0.6998.108")
            ),
            PhoneVersionProfile(
                "a15_pixel8p", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_15, "Android 15",
                "Google Pixel 8 Pro", "Pixel 8 Pro", "AP4A.250105.002", "Chrome 133",
                androidUa("15", "Pixel 8 Pro Build/AP4A.250105.002", "133.0.6943.137")
            ),
            PhoneVersionProfile(
                "a15_xiaomi15", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_15, "Android 15",
                "Xiaomi 15", "24129PN74G", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "24129PN74G Build/AP3A.240905.015.A2", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_rn14pp", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_15, "Android 15",
                "Redmi Note 14 Pro+", "24115RA8EG", "AP3A.240905.015.A2", "Chrome 133",
                androidUa("15", "24115RA8EG Build/AP3A.240905.015.A2", "133.0.6943.137")
            ),
            PhoneVersionProfile(
                "a15_op13", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_15, "Android 15",
                "OnePlus 13", "CPH2653", "AP3A.240617.008", "Chrome 134",
                androidUa("15", "CPH2653 Build/AP3A.240617.008", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_op12", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_15, "Android 15",
                "OnePlus 12", "CPH2581", "AP3A.240617.008", "Chrome 133",
                androidUa("15", "CPH2581 Build/AP3A.240617.008", "133.0.6943.137")
            ),
            PhoneVersionProfile(
                "a15_findx8p", PhoneBrand.OPPO, PhoneOsFamily.ANDROID_15, "Android 15",
                "OPPO Find X8 Pro", "CPH2659", "AP3A.240617.008", "Chrome 134",
                androidUa("15", "CPH2659 Build/AP3A.240617.008", "134.0.6998.108")
            ),
            PhoneVersionProfile(
                "a15_x200p", PhoneBrand.VIVO, PhoneOsFamily.ANDROID_15, "Android 15",
                "Vivo X200 Pro", "V2413", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "V2413 Build/AP3A.240905.015.A2", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_iqoo13", PhoneBrand.VIVO, PhoneOsFamily.ANDROID_15, "Android 15",
                "iQOO 13", "I2401", "AP3A.240905.015.A2", "Chrome 133",
                androidUa("15", "I2401 Build/AP3A.240905.015.A2", "133.0.6943.137")
            ),
            PhoneVersionProfile(
                "a15_gt7p", PhoneBrand.REALME, PhoneOsFamily.ANDROID_15, "Android 15",
                "Realme GT 7 Pro", "RMX5011", "AP3A.240617.008", "Chrome 133",
                androidUa("15", "RMX5011 Build/AP3A.240617.008", "133.0.6943.121")
            ),
            PhoneVersionProfile(
                "a15_nothing2ap", PhoneBrand.NOTHING, PhoneOsFamily.ANDROID_15, "Android 15",
                "Nothing Phone (2a) Plus", "A142P", "AP3A.240905.015.A2", "Chrome 134",
                androidUa("15", "A142P Build/AP3A.240905.015.A2", "134.0.6998.96")
            ),
            PhoneVersionProfile(
                "a15_rog9", PhoneBrand.ASUS, PhoneOsFamily.ANDROID_15, "Android 15",
                "ASUS ROG Phone 9", "ASUS_AI2501", "AP3A.240905.015", "Chrome 134",
                androidUa("15", "ASUS_AI2501 Build/AP3A.240905.015", "134.0.6998.135")
            ),
            PhoneVersionProfile(
                "a15_magic7p", PhoneBrand.HONOR, PhoneOsFamily.ANDROID_15, "Android 15",
                "Honor Magic7 Pro", "PTP-N49", "AP3A.240905.015", "Chrome 133",
                androidUa("15", "PTP-N49 Build/AP3A.240905.015", "133.0.6943.137")
            ),

            // ==================== ANDROID 14 ====================
            PhoneVersionProfile(
                "a14_s24u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy S24 Ultra", "SM-S928B", "UP1A.231005.007", "Chrome 131",
                androidUa("14", "SM-S928B Build/UP1A.231005.007", "131.0.6778.200")
            ),
            PhoneVersionProfile(
                "a14_s24u_us", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy S24 Ultra (US)", "SM-S928U", "UP1A.231005.007", "Chrome 130",
                androidUa("14", "SM-S928U Build/UP1A.231005.007", "130.0.6723.107")
            ),
            PhoneVersionProfile(
                "a14_s24p", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy S24+", "SM-S926B", "UP1A.231005.007", "Chrome 129",
                androidUa("14", "SM-S926B Build/UP1A.231005.007", "129.0.6668.100")
            ),
            PhoneVersionProfile(
                "a14_s23u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy S23 Ultra", "SM-S918B", "UP1A.231005.007", "Chrome 128",
                androidUa("14", "SM-S918B Build/UP1A.231005.007", "128.0.6613.146")
            ),
            PhoneVersionProfile(
                "a14_a35", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy A35 5G", "SM-A356B", "UP1A.231005.007", "Chrome 127",
                androidUa("14", "SM-A356B Build/UP1A.231005.007", "127.0.6533.103")
            ),
            PhoneVersionProfile(
                "a14_a15", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_14, "Android 14",
                "Samsung Galaxy A15", "SM-A155F", "UP1A.231005.007", "Chrome 126",
                androidUa("14", "SM-A155F Build/UP1A.231005.007", "126.0.6478.188")
            ),
            PhoneVersionProfile(
                "a14_pixel8", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_14, "Android 14",
                "Google Pixel 8", "Pixel 8", "AP2A.240905.003", "Chrome 130",
                androidUa("14", "Pixel 8 Build/AP2A.240905.003", "130.0.6723.102")
            ),
            PhoneVersionProfile(
                "a14_pixel7a", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_14, "Android 14",
                "Google Pixel 7a", "Pixel 7a", "AP2A.240805.005", "Chrome 128",
                androidUa("14", "Pixel 7a Build/AP2A.240805.005", "128.0.6613.127")
            ),
            PhoneVersionProfile(
                "a14_xiaomi14", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_14, "Android 14",
                "Xiaomi 14", "23127PN0CG", "UKQ1.230804.001", "Chrome 129",
                androidUa("14", "23127PN0CG Build/UKQ1.230804.001", "129.0.6668.100")
            ),
            PhoneVersionProfile(
                "a14_rn13p", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_14, "Android 14",
                "Redmi Note 13 Pro 5G", "2312DRA50G", "UKQ1.231003.002", "Chrome 128",
                androidUa("14", "2312DRA50G Build/UKQ1.231003.002", "128.0.6613.146")
            ),
            PhoneVersionProfile(
                "a14_pocof6", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_14, "Android 14",
                "POCO F6", "24069PC21G", "UKQ1.240116.001", "Chrome 129",
                androidUa("14", "24069PC21G Build/UKQ1.240116.001", "129.0.6668.81")
            ),
            PhoneVersionProfile(
                "a14_nord4", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_14, "Android 14",
                "OnePlus Nord 4", "CPH2663", "UKQ1.230924.001", "Chrome 128",
                androidUa("14", "CPH2663 Build/UKQ1.230924.001", "128.0.6613.146")
            ),
            PhoneVersionProfile(
                "a14_reno12", PhoneBrand.OPPO, PhoneOsFamily.ANDROID_14, "Android 14",
                "OPPO Reno 12 Pro", "CPH2629", "UP1A.231005.007", "Chrome 127",
                androidUa("14", "CPH2629 Build/UP1A.231005.007", "127.0.6533.103")
            ),
            PhoneVersionProfile(
                "a14_vivov40", PhoneBrand.VIVO, PhoneOsFamily.ANDROID_14, "Android 14",
                "Vivo V40 5G", "V2348", "UP1A.231005.007", "Chrome 128",
                androidUa("14", "V2348 Build/UP1A.231005.007", "128.0.6613.127")
            ),
            PhoneVersionProfile(
                "a14_gt6", PhoneBrand.REALME, PhoneOsFamily.ANDROID_14, "Android 14",
                "Realme GT 6", "RMX3851", "UKQ1.240116.001", "Chrome 128",
                androidUa("14", "RMX3851 Build/UKQ1.240116.001", "128.0.6613.99")
            ),
            PhoneVersionProfile(
                "a14_edge50u", PhoneBrand.MOTOROLA, PhoneOsFamily.ANDROID_14, "Android 14",
                "Motorola Edge 50 Ultra", "XT2401-1", "U1UX34.56-77-1", "Chrome 129",
                androidUa("14", "XT2401-1 Build/U1UX34.56-77-1", "129.0.6668.100")
            ),
            PhoneVersionProfile(
                "a14_motog85", PhoneBrand.MOTOROLA, PhoneOsFamily.ANDROID_14, "Android 14",
                "Motorola Moto G85 5G", "XT2427-2", "U1UO34.101-42", "Chrome 127",
                androidUa("14", "XT2427-2 Build/U1UO34.101-42", "127.0.6533.103")
            ),
            PhoneVersionProfile(
                "a14_nothing2", PhoneBrand.NOTHING, PhoneOsFamily.ANDROID_14, "Android 14",
                "Nothing Phone (2)", "A065", "UP1A.231005.007", "Chrome 129",
                androidUa("14", "A065 Build/UP1A.231005.007", "129.0.6668.70")
            ),
            PhoneVersionProfile(
                "a14_xperia1vi", PhoneBrand.SONY, PhoneOsFamily.ANDROID_14, "Android 14",
                "Sony Xperia 1 VI", "XQ-EC72", "69.0.A.2.36", "Chrome 128",
                androidUa("14", "XQ-EC72 Build/69.0.A.2.36", "128.0.6613.146")
            ),
            PhoneVersionProfile(
                "a14_zenfone11u", PhoneBrand.ASUS, PhoneOsFamily.ANDROID_14, "Android 14",
                "ASUS Zenfone 11 Ultra", "ASUS_AI2401_H", "UKQ1.230924.001", "Chrome 127",
                androidUa("14", "ASUS_AI2401_H Build/UKQ1.230924.001", "127.0.6533.103")
            ),
            PhoneVersionProfile(
                "a14_infinix_z40", PhoneBrand.INFINIX_TECNO, PhoneOsFamily.ANDROID_14, "Android 14",
                "Infinix Zero 40 5G", "X6861", "UP1A.231005.007", "Chrome 127",
                androidUa("14", "X6861 Build/UP1A.231005.007", "127.0.6533.84")
            ),
            PhoneVersionProfile(
                "a14_tecno_c30p", PhoneBrand.INFINIX_TECNO, PhoneOsFamily.ANDROID_14, "Android 14",
                "Tecno Camon 30 Pro", "CL8", "UP1A.231005.007", "Chrome 126",
                androidUa("14", "CL8 Build/UP1A.231005.007", "126.0.6478.188")
            ),

            // ==================== ANDROID 13 ====================
            PhoneVersionProfile(
                "a13_s23u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_13, "Android 13",
                "Samsung Galaxy S23 Ultra", "SM-S918B", "TP1A.220624.014", "Chrome 122",
                androidUa("13", "SM-S918B Build/TP1A.220624.014", "122.0.6261.119")
            ),
            PhoneVersionProfile(
                "a13_s22u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_13, "Android 13",
                "Samsung Galaxy S22 Ultra", "SM-S908B", "TP1A.220624.014", "Chrome 120",
                androidUa("13", "SM-S908B Build/TP1A.220624.014", "120.0.6099.230")
            ),
            PhoneVersionProfile(
                "a13_a54", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_13, "Android 13",
                "Samsung Galaxy A54 5G", "SM-A546B", "TP1A.220624.014", "Chrome 119",
                androidUa("13", "SM-A546B Build/TP1A.220624.014", "119.0.6045.193")
            ),
            PhoneVersionProfile(
                "a13_pixel7p", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_13, "Android 13",
                "Google Pixel 7 Pro", "Pixel 7 Pro", "TQ3A.230901.001", "Chrome 118",
                androidUa("13", "Pixel 7 Pro Build/TQ3A.230901.001", "118.0.5993.111")
            ),
            PhoneVersionProfile(
                "a13_rn12p", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_13, "Android 13",
                "Redmi Note 12 Pro 5G", "22101316G", "TP1A.220624.014", "Chrome 121",
                androidUa("13", "22101316G Build/TP1A.220624.014", "121.0.6167.178")
            ),
            PhoneVersionProfile(
                "a13_op11", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_13, "Android 13",
                "OnePlus 11 5G", "CPH2449", "TP1A.220905.001", "Chrome 120",
                androidUa("13", "CPH2449 Build/TP1A.220905.001", "120.0.6099.210")
            ),
            PhoneVersionProfile(
                "a13_xperia1v", PhoneBrand.SONY, PhoneOsFamily.ANDROID_13, "Android 13",
                "Sony Xperia 1 V", "XQ-DQ72", "67.1.A.2.220", "Chrome 119",
                androidUa("13", "XQ-DQ72 Build/67.1.A.2.220", "119.0.6045.163")
            ),
            PhoneVersionProfile(
                "a13_nokia_xr21", PhoneBrand.NOKIA, PhoneOsFamily.ANDROID_13, "Android 13",
                "Nokia XR21", "TA-1486", "TP1A.220624.014", "Chrome 118",
                androidUa("13", "TA-1486 Build/TP1A.220624.014", "118.0.5993.80")
            ),

            // ==================== ANDROID 12 ====================
            PhoneVersionProfile(
                "a12_s21u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_12, "Android 12",
                "Samsung Galaxy S21 Ultra", "SM-G998B", "SP1A.210812.016", "Chrome 112",
                androidUa("12", "SM-G998B Build/SP1A.210812.016", "112.0.5615.136")
            ),
            PhoneVersionProfile(
                "a12_note20u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_12, "Android 12",
                "Samsung Galaxy Note 20 Ultra", "SM-N986B", "SP1A.210812.016", "Chrome 110",
                androidUa("12", "SM-N986B Build/SP1A.210812.016", "110.0.5481.153")
            ),
            PhoneVersionProfile(
                "a12_a52s", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_12, "Android 12",
                "Samsung Galaxy A52s 5G", "SM-A528B", "SP1A.210812.016", "Chrome 109",
                androidUa("12", "SM-A528B Build/SP1A.210812.016", "109.0.5414.117")
            ),
            PhoneVersionProfile(
                "a12_pixel6", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_12, "Android 12",
                "Google Pixel 6", "Pixel 6", "SQ3A.220705.004", "Chrome 114",
                androidUa("12", "Pixel 6 Build/SQ3A.220705.004", "114.0.5735.196")
            ),
            PhoneVersionProfile(
                "a12_rn11", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_12, "Android 12",
                "Redmi Note 11", "2201117TG", "SKQ1.211103.001", "Chrome 111",
                androidUa("12", "2201117TG Build/SKQ1.211103.001", "111.0.5563.116")
            ),
            PhoneVersionProfile(
                "a12_op10p", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_12, "Android 12",
                "OnePlus 10 Pro", "NE2213", "SKQ1.211113.001", "Chrome 112",
                androidUa("12", "NE2213 Build/SKQ1.211113.001", "112.0.5615.136")
            ),
            PhoneVersionProfile(
                "a12_huaweip50", PhoneBrand.HUAWEI, PhoneOsFamily.ANDROID_12, "Android 12",
                "Huawei P50 Pro", "JAD-LX9", "HUAWEIJAD-L29", "Chrome 108",
                androidUa("12", "JAD-LX9 Build/HUAWEIJAD-L29", "108.0.5359.128")
            ),

            // ==================== ANDROID 11 ====================
            PhoneVersionProfile(
                "a11_s20u", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_11, "Android 11",
                "Samsung Galaxy S20 Ultra", "SM-G988B", "RP1A.200720.012", "Chrome 103",
                androidUa("11", "SM-G988B Build/RP1A.200720.012", "103.0.5060.129")
            ),
            PhoneVersionProfile(
                "a11_a51", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_11, "Android 11",
                "Samsung Galaxy A51", "SM-A515F", "RP1A.200720.012", "Chrome 101",
                androidUa("11", "SM-A515F Build/RP1A.200720.012", "101.0.4951.61")
            ),
            PhoneVersionProfile(
                "a11_pixel5", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_11, "Android 11",
                "Google Pixel 5", "Pixel 5", "RQ3A.211001.001", "Chrome 104",
                androidUa("11", "Pixel 5 Build/RQ3A.211001.001", "104.0.5112.97")
            ),
            PhoneVersionProfile(
                "a11_rn10p", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_11, "Android 11",
                "Redmi Note 10 Pro", "M2101K6G", "RKQ1.200826.002", "Chrome 102",
                androidUa("11", "M2101K6G Build/RKQ1.200826.002", "102.0.5005.125")
            ),
            PhoneVersionProfile(
                "a11_op9", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_11, "Android 11",
                "OnePlus 9", "LE2113", "RKQ1.201105.002", "Chrome 103",
                androidUa("11", "LE2113 Build/RKQ1.201105.002", "103.0.5060.71")
            ),
            PhoneVersionProfile(
                "a11_oppo_reno5", PhoneBrand.OPPO, PhoneOsFamily.ANDROID_11, "Android 11",
                "OPPO Reno 5", "CPH2159", "RKQ1.200903.002", "Chrome 100",
                androidUa("11", "CPH2159 Build/RKQ1.200903.002", "100.0.4896.127")
            ),

            // ==================== ANDROID 10 ====================
            PhoneVersionProfile(
                "a10_s10", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_10, "Android 10",
                "Samsung Galaxy S10", "SM-G973F", "QP1A.190711.020", "Chrome 94",
                androidUa("10", "SM-G973F Build/QP1A.190711.020", "94.0.4606.85")
            ),
            PhoneVersionProfile(
                "a10_note9", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_10, "Android 10",
                "Samsung Galaxy Note 9", "SM-N960F", "QP1A.190711.020", "Chrome 91",
                androidUa("10", "SM-N960F Build/QP1A.190711.020", "91.0.4472.164")
            ),
            PhoneVersionProfile(
                "a10_pixel4xl", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_10, "Android 10",
                "Google Pixel 4 XL", "Pixel 4 XL", "QD4A.200805.003", "Chrome 95",
                androidUa("10", "Pixel 4 XL Build/QD4A.200805.003", "95.0.4638.74")
            ),
            PhoneVersionProfile(
                "a10_rn9p", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_10, "Android 10",
                "Redmi Note 9 Pro", "Redmi Note 9 Pro", "QKQ1.191215.002", "Chrome 92",
                androidUa("10", "Redmi Note 9 Pro Build/QKQ1.191215.002", "92.0.4515.159")
            ),
            PhoneVersionProfile(
                "a10_op7tp", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_10, "Android 10",
                "OnePlus 7T Pro", "HD1913", "QKQ1.190716.003", "Chrome 93",
                androidUa("10", "HD1913 Build/QKQ1.190716.003", "93.0.4577.82")
            ),
            PhoneVersionProfile(
                "a10_p30p", PhoneBrand.HUAWEI, PhoneOsFamily.ANDROID_10, "Android 10",
                "Huawei P30 Pro", "VOG-L29", "HUAWEIVOG-L29", "Chrome 90",
                androidUa("10", "VOG-L29 Build/HUAWEIVOG-L29", "90.0.4430.210")
            ),

            // ==================== ANDROID 9 PIE ====================
            PhoneVersionProfile(
                "a9_s9", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_9, "Android 9 Pie",
                "Samsung Galaxy S9", "SM-G960F", "PPR1.180610.011", "Chrome 86",
                androidUa("9", "SM-G960F Build/PPR1.180610.011", "86.0.4240.198")
            ),
            PhoneVersionProfile(
                "a9_pixel3xl", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_9, "Android 9 Pie",
                "Google Pixel 3 XL", "Pixel 3 XL", "PQ3A.190801.002", "Chrome 85",
                androidUa("9", "Pixel 3 XL Build/PQ3A.190801.002", "85.0.4183.127")
            ),
            PhoneVersionProfile(
                "a9_rn7", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_9, "Android 9 Pie",
                "Redmi Note 7", "Redmi Note 7", "PKQ1.180904.001", "Chrome 84",
                androidUa("9", "Redmi Note 7 Build/PKQ1.180904.001", "84.0.4147.125")
            ),
            PhoneVersionProfile(
                "a9_xz3", PhoneBrand.SONY, PhoneOsFamily.ANDROID_9, "Android 9 Pie",
                "Sony Xperia XZ3", "H8416", "52.0.A.11.32", "Chrome 81",
                androidUa("9", "H8416 Build/52.0.A.11.32", "81.0.4044.138")
            ),
            PhoneVersionProfile(
                "a9_nokia71", PhoneBrand.NOKIA, PhoneOsFamily.ANDROID_9, "Android 9 Pie",
                "Nokia 7.1", "Nokia 7.1", "PPR1.180610.011", "Chrome 83",
                androidUa("9", "Nokia 7.1 Build/PPR1.180610.011", "83.0.4103.106")
            ),

            // ==================== ANDROID 8 OREO ====================
            PhoneVersionProfile(
                "a8_s8", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_8, "Android 8.0 Oreo",
                "Samsung Galaxy S8", "SM-G950F", "R16NW", "Chrome 78",
                androidUa("8.0.0", "SM-G950F Build/R16NW", "78.0.3904.108")
            ),
            PhoneVersionProfile(
                "a8_pixel2", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_8, "Android 8.1 Oreo",
                "Google Pixel 2", "Pixel 2", "OPM2.171026.006", "Chrome 77",
                androidUa("8.1.0", "Pixel 2 Build/OPM2.171026.006", "77.0.3865.116")
            ),
            PhoneVersionProfile(
                "a8_rn5p", PhoneBrand.XIAOMI, PhoneOsFamily.ANDROID_8, "Android 8.1 Oreo",
                "Redmi Note 5 Pro", "Redmi Note 5 Pro", "OPM1.171019.011", "Chrome 76",
                androidUa("8.1.0", "Redmi Note 5 Pro Build/OPM1.171019.011", "76.0.3809.132")
            ),
            PhoneVersionProfile(
                "a8_op5t", PhoneBrand.ONEPLUS, PhoneOsFamily.ANDROID_8, "Android 8.1 Oreo",
                "OnePlus 5T", "ONEPLUS A5010", "OPM1.171019.011", "Chrome 75",
                androidUa("8.1.0", "ONEPLUS A5010 Build/OPM1.171019.011", "75.0.3770.143")
            ),

            // ==================== ANDROID 7 NOUGAT ====================
            PhoneVersionProfile(
                "a7_s7", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_7, "Android 7.0 Nougat",
                "Samsung Galaxy S7", "SM-G930F", "NRD90M", "Chrome 68",
                androidUa("7.0", "SM-G930F Build/NRD90M", "68.0.3440.91")
            ),
            PhoneVersionProfile(
                "a7_pixel1", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_7, "Android 7.1.2 Nougat",
                "Google Pixel", "Pixel", "N2G47O", "Chrome 67",
                androidUa("7.1.2", "Pixel Build/N2G47O", "67.0.3396.87")
            ),
            PhoneVersionProfile(
                "a7_motog5p", PhoneBrand.MOTOROLA, PhoneOsFamily.ANDROID_7, "Android 7.0 Nougat",
                "Moto G5 Plus", "Moto G (5) Plus", "NPN25.137-93", "Chrome 66",
                androidUa("7.0", "Moto G (5) Plus Build/NPN25.137-93", "66.0.3359.158")
            ),

            // ==================== ANDROID 6 MARSHMALLOW ====================
            PhoneVersionProfile(
                "a6_s6", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_6, "Android 6.0.1 Marshmallow",
                "Samsung Galaxy S6", "SM-G920F", "MMB29K", "Chrome 60",
                androidUa("6.0.1", "SM-G920F Build/MMB29K", "60.0.3112.116")
            ),
            PhoneVersionProfile(
                "a6_nexus6p", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_6, "Android 6.0.1 Marshmallow",
                "Huawei Nexus 6P", "Nexus 6P", "MTC20F", "Chrome 58",
                androidUa("6.0.1", "Nexus 6P Build/MTC20F", "58.0.3029.83")
            ),
            PhoneVersionProfile(
                "a6_j5_2016", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_6, "Android 6.0.1 Marshmallow",
                "Samsung Galaxy J5 (2016)", "SM-J510F", "MMB29M", "Chrome 59",
                androidUa("6.0.1", "SM-J510F Build/MMB29M", "59.0.3071.125")
            ),

            // ==================== ANDROID 5 LOLLIPOP ====================
            PhoneVersionProfile(
                "a5_s5", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_5, "Android 5.0 Lollipop",
                "Samsung Galaxy S5", "SM-G900F", "LRX21T", "Chrome 52",
                androidUa("5.0", "SM-G900F Build/LRX21T", "52.0.2743.98")
            ),
            PhoneVersionProfile(
                "a5_nexus6", PhoneBrand.MOTOROLA, PhoneOsFamily.ANDROID_5, "Android 5.1.1 Lollipop",
                "Motorola Nexus 6", "Nexus 6", "LMY47Z", "Chrome 51",
                androidUa("5.1.1", "Nexus 6 Build/LMY47Z", "51.0.2704.81")
            ),
            PhoneVersionProfile(
                "a5_zenfone2", PhoneBrand.ASUS, PhoneOsFamily.ANDROID_5, "Android 5.0 Lollipop",
                "ASUS ZenFone 2", "ASUS_Z00AD", "LRX21V", "Chrome 50",
                androidUa("5.0", "ASUS_Z00AD Build/LRX21V", "50.0.2661.89")
            ),

            // ==================== ANDROID 4.4 KITKAT ====================
            PhoneVersionProfile(
                "a44_s4", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_4_4, "Android 4.4.2 KitKat",
                "Samsung Galaxy S4", "GT-I9500", "KOT49H", "Chrome 44",
                androidUa("4.4.2", "GT-I9500 Build/KOT49H", "44.0.2403.133")
            ),
            PhoneVersionProfile(
                "a44_note3", PhoneBrand.SAMSUNG, PhoneOsFamily.ANDROID_4_4, "Android 4.4.2 KitKat",
                "Samsung Galaxy Note 3", "SM-N9005", "KOT49H", "Chrome 43",
                androidUa("4.4.2", "SM-N9005 Build/KOT49H", "43.0.2357.93")
            ),
            PhoneVersionProfile(
                "a44_nexus5", PhoneBrand.GOOGLE_PIXEL, PhoneOsFamily.ANDROID_4_4, "Android 4.4.4 KitKat",
                "LG Nexus 5", "Nexus 5", "KTU84P", "Chrome 45",
                androidUa("4.4.4", "Nexus 5 Build/KTU84P", "45.0.2454.94")
            ),
            PhoneVersionProfile(
                "a44_xperiaz2", PhoneBrand.SONY, PhoneOsFamily.ANDROID_4_4, "Android 4.4.4 KitKat",
                "Sony Xperia Z2", "D6503", "23.0.1.A.0.167", "Chrome 42",
                androidUa("4.4.4", "D6503 Build/23.0.1.A.0.167", "42.0.2311.111")
            ),
            PhoneVersionProfile(
                "a44_motog2", PhoneBrand.MOTOROLA, PhoneOsFamily.ANDROID_4_4, "Android 4.4.4 KitKat",
                "Moto G (2nd Gen)", "XT1068", "KXB21.85-23", "Chrome 41",
                androidUa("4.4.4", "XT1068 Build/KXB21.85-23", "41.0.2272.96")
            ),

            // ==================== IPHONE iOS 18 ====================
            PhoneVersionProfile(
                "ios184_16pm", PhoneBrand.APPLE, PhoneOsFamily.IOS_18, "iOS 18.4",
                "iPhone 16 Pro Max", "iPhone17,2", "22E240", "Safari 18.4",
                iosUa("18_4", "605.1.15", "15E148", "18.4")
            ),
            PhoneVersionProfile(
                "ios183_16p", PhoneBrand.APPLE, PhoneOsFamily.IOS_18, "iOS 18.3.2",
                "iPhone 16 Pro", "iPhone17,1", "22D82", "Safari 18.3",
                iosUa("18_3_2", "605.1.15", "15E148", "18.3")
            ),
            PhoneVersionProfile(
                "ios182_16", PhoneBrand.APPLE, PhoneOsFamily.IOS_18, "iOS 18.2",
                "iPhone 16 / 16 Plus", "iPhone17,3", "22C152", "Safari 18.2",
                iosUa("18_2", "605.1.15", "15E148", "18.2")
            ),
            PhoneVersionProfile(
                "ios181_16e", PhoneBrand.APPLE, PhoneOsFamily.IOS_18, "iOS 18.1",
                "iPhone 16e / 15 Pro", "iPhone16,1", "22B83", "Safari 18.1",
                iosUa("18_1", "605.1.15", "15E148", "18.1")
            ),

            // ==================== IPHONE iOS 17 ====================
            PhoneVersionProfile(
                "ios176_15pm", PhoneBrand.APPLE, PhoneOsFamily.IOS_17, "iOS 17.6.1",
                "iPhone 15 Pro Max", "iPhone16,2", "21G101", "Safari 17.6",
                iosUa("17_6_1", "605.1.15", "15E148", "17.6")
            ),
            PhoneVersionProfile(
                "ios174_15", PhoneBrand.APPLE, PhoneOsFamily.IOS_17, "iOS 17.4",
                "iPhone 15 / 14 Pro", "iPhone15,4", "21E219", "Safari 17.4",
                iosUa("17_4", "605.1.15", "15E148", "17.4")
            ),
            PhoneVersionProfile(
                "ios170_se3", PhoneBrand.APPLE, PhoneOsFamily.IOS_17, "iOS 17.0",
                "iPhone SE (3rd Gen) / 13", "iPhone14,6", "21A329", "Safari 17.0",
                iosUa("17_0", "605.1.15", "15E148", "17.0")
            ),

            // ==================== IPHONE iOS 16 ====================
            PhoneVersionProfile(
                "ios167_14", PhoneBrand.APPLE, PhoneOsFamily.IOS_16, "iOS 16.7",
                "iPhone 14 / 13 Pro", "iPhone14,7", "20H19", "Safari 16.6",
                iosUa("16_7", "605.1.15", "15E148", "16.6")
            ),
            PhoneVersionProfile(
                "ios164_12pm", PhoneBrand.APPLE, PhoneOsFamily.IOS_16, "iOS 16.4",
                "iPhone 12 Pro Max", "iPhone13,4", "20E247", "Safari 16.4",
                iosUa("16_4", "605.1.15", "15E148", "16.4")
            ),

            // ==================== IPHONE iOS 15 ====================
            PhoneVersionProfile(
                "ios158_12", PhoneBrand.APPLE, PhoneOsFamily.IOS_15, "iOS 15.8",
                "iPhone 12 / 11", "iPhone13,2", "19H384", "Safari 15.6",
                iosUa("15_8", "605.1.15", "15E148", "15.6")
            ),
            PhoneVersionProfile(
                "ios155_se2", PhoneBrand.APPLE, PhoneOsFamily.IOS_15, "iOS 15.5",
                "iPhone SE (2nd Gen) / XR", "iPhone12,8", "19F77", "Safari 15.5",
                iosUa("15_5", "605.1.15", "15E148", "15.5")
            ),

            // ==================== IPHONE iOS 14 ====================
            PhoneVersionProfile(
                "ios148_11", PhoneBrand.APPLE, PhoneOsFamily.IOS_14, "iOS 14.8",
                "iPhone 11 / XS", "iPhone12,1", "18H17", "Safari 14.1.2",
                iosUa("14_8", "605.1.15", "15E148", "14.1.2")
            ),
            PhoneVersionProfile(
                "ios144_8p", PhoneBrand.APPLE, PhoneOsFamily.IOS_14, "iOS 14.4",
                "iPhone 8 Plus / X", "iPhone10,5", "18D52", "Safari 14.0.3",
                iosUa("14_4", "605.1.15", "15E148", "14.0.3")
            ),

            // ==================== IPHONE LEGACY iOS 10–13 ====================
            PhoneVersionProfile(
                "ios137_x", PhoneBrand.APPLE, PhoneOsFamily.IOS_LEGACY, "iOS 13.7",
                "iPhone X / 8", "iPhone10,6", "17H35", "Safari 13.1.2",
                iosUa("13_7", "605.1.15", "15E148", "13.1.2")
            ),
            PhoneVersionProfile(
                "ios125_6", PhoneBrand.APPLE, PhoneOsFamily.IOS_LEGACY, "iOS 12.5.7",
                "iPhone 6 / 6 Plus", "iPhone7,2", "16H81", "Safari 12.1.2",
                iosUa("12_5_7", "605.1.15", "15E148", "12.1.2")
            ),
            PhoneVersionProfile(
                "ios114_7", PhoneBrand.APPLE, PhoneOsFamily.IOS_LEGACY, "iOS 11.4.1",
                "iPhone 7 / 6s", "iPhone9,1", "15G77", "Safari 11.0",
                iosUa("11_4_1", "605.1.15", "15E148", "11.0")
            ),
            PhoneVersionProfile(
                "ios103_5s", PhoneBrand.APPLE, PhoneOsFamily.IOS_LEGACY, "iOS 10.3.3",
                "iPhone 5s / 6", "iPhone6,1", "14G60", "Safari 10.0",
                iosUa("10_3_3", "603.3.8", "14G60", "10.0")
            ),

            // ==================== DESKTOP WINDOWS & MACOS ====================
            PhoneVersionProfile(
                "win11_chrome134", PhoneBrand.DESKTOP, PhoneOsFamily.WINDOWS, "Windows 11",
                "Windows 11 PC (Chrome)", "x64", "NT 10.0", "Chrome 134",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
            ),
            PhoneVersionProfile(
                "win11_edge134", PhoneBrand.DESKTOP, PhoneOsFamily.WINDOWS, "Windows 11",
                "Windows 11 PC (Edge)", "x64", "NT 10.0", "Edge 134",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36 Edg/134.0.0.0"
            ),
            PhoneVersionProfile(
                "win10_firefox136", PhoneBrand.DESKTOP, PhoneOsFamily.WINDOWS, "Windows 10",
                "Windows 10 PC (Firefox)", "x64", "NT 10.0", "Firefox 136",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:136.0) Gecko/20100101 Firefox/136.0"
            ),
            PhoneVersionProfile(
                "win7_chrome109", PhoneBrand.DESKTOP, PhoneOsFamily.WINDOWS, "Windows 7",
                "Windows 7 Legacy PC", "x64", "NT 6.1", "Chrome 109",
                "Mozilla/5.0 (Windows NT 6.1; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/109.0.0.0 Safari/537.36"
            ),
            PhoneVersionProfile(
                "mac15_safari", PhoneBrand.DESKTOP, PhoneOsFamily.MACOS, "macOS Sequoia 15",
                "MacBook Pro (Safari)", "Mac15,6", "15.3", "Safari 18.3",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.3 Safari/605.1.15"
            ),
            PhoneVersionProfile(
                "mac14_chrome134", PhoneBrand.DESKTOP, PhoneOsFamily.MACOS, "macOS Sonoma 14",
                "Mac Desktop (Chrome)", "Mac14,2", "14.6", "Chrome 134",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
            ),
            PhoneVersionProfile(
                "mac_firefox136", PhoneBrand.DESKTOP, PhoneOsFamily.MACOS, "macOS Sequoia",
                "Mac Desktop (Firefox)", "x86_64", "15.0", "Firefox 136",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10.15; rv:136.0) Gecko/20100101 Firefox/136.0"
            )
        )
    }
}
