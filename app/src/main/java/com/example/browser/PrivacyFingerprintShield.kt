package com.example.browser

import androidx.webkit.UserAgentMetadata
import java.util.Date
import java.util.Locale
import java.util.Random
import java.util.TimeZone
import kotlin.math.abs

object PrivacyFingerprintShield {

    const val MASKED_DEFAULT_UA =
        "Mozilla/5.0 (Linux; Android 15; SM-S938B Build/AP3A.240905.015.A2) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.6998.135 Mobile Safari/537.36"

    data class ScreenPreset(
        val width: Int,
        val height: Int,
        val dpr: Double
    )

    data class GpuPreset(
        val vendor: String,
        val renderer: String,
        val shortName: String
    )

    data class ParsedUaSpec(
        val ua: String,
        val platform: String,
        val platformVersion: String,
        val model: String,
        val isMobile: Boolean,
        val chromeFullVersion: String,
        val chromeMajorVersion: String,
        val architecture: String,
        val bitness: Int,
        val jsPlatform: String,
        val jsVendor: String,
        val hardwareConcurrency: Int,
        val deviceMemory: Int,
        val maxTouchPoints: Int,
        val gpuVendor: String,
        val gpuRenderer: String,
        val gpuShortName: String,
        val screenWidth: Int,
        val screenHeight: Int,
        val devicePixelRatio: Double,
        val batteryLevel: Double,
        val batteryCharging: Boolean,
        val batteryTimeSec: Int,
        val netDownlinkMbps: Double,
        val netRttMs: Int,
        val audioMicId: String,
        val cameraId: String,
        val speakerId: String,
        val mediaGroupId: String,
        val canvasDelta: Int,
        val audioNoiseSign: Int
    )

    private val androidGpus = listOf(
        GpuPreset("Qualcomm", "Adreno (TM) 830", "Adreno 830"),
        GpuPreset("Qualcomm", "Adreno (TM) 750", "Adreno 750"),
        GpuPreset("Qualcomm", "Adreno (TM) 740", "Adreno 740"),
        GpuPreset("Qualcomm", "Adreno (TM) 735", "Adreno 735"),
        GpuPreset("Qualcomm", "Adreno (TM) 730", "Adreno 730"),
        GpuPreset("Qualcomm", "Adreno (TM) 710", "Adreno 710"),
        GpuPreset("Qualcomm", "Adreno (TM) 650", "Adreno 650"),
        GpuPreset("Qualcomm", "Adreno (TM) 642L", "Adreno 642L"),
        GpuPreset("Qualcomm", "Adreno (TM) 619", "Adreno 619"),
        GpuPreset("ARM", "Mali-G720-Immortalis MC12", "Mali-G720"),
        GpuPreset("ARM", "Mali-G715-Immortalis MC11", "Mali-G715"),
        GpuPreset("ARM", "Mali-G710 MC10", "Mali-G710"),
        GpuPreset("ARM", "Mali-G615 MC6", "Mali-G615"),
        GpuPreset("ARM", "Mali-G78 MP14", "Mali-G78"),
        GpuPreset("Samsung", "Samsung Xclipse 940", "Xclipse 940")
    )

    private val mobileScreens = listOf(
        ScreenPreset(360, 800, 3.0),
        ScreenPreset(384, 854, 2.8125),
        ScreenPreset(390, 844, 3.0),
        ScreenPreset(393, 873, 2.75),
        ScreenPreset(412, 915, 2.625),
        ScreenPreset(412, 892, 3.5),
        ScreenPreset(430, 932, 3.0),
        ScreenPreset(375, 812, 3.0),
        ScreenPreset(402, 874, 3.0)
    )

    private val windowsGpus = listOf(
        GpuPreset("Google Inc. (NVIDIA)", "ANGLE (NVIDIA, NVIDIA GeForce RTX 4060 Direct3D11 vs_5_0 ps_5_0, D3D11)", "RTX 4060"),
        GpuPreset("Google Inc. (Intel)", "ANGLE (Intel, Intel(R) Iris(R) Xe Graphics Direct3D11 vs_5_0 ps_5_0, D3D11)", "Iris Xe"),
        GpuPreset("Google Inc. (AMD)", "ANGLE (AMD, AMD Radeon RX 6700 XT Direct3D11 vs_5_0 ps_5_0, D3D11)", "RX 6700 XT")
    )

    private val macGpus = listOf(
        GpuPreset("Apple Inc.", "Apple M3", "Apple M3"),
        GpuPreset("Apple Inc.", "Apple M2", "Apple M2"),
        GpuPreset("Apple Inc.", "Apple M4", "Apple M4")
    )

    private fun seededHexId(rng: Random): String {
        val sb = StringBuilder(64)
        val hex = "0123456789abcdef"
        repeat(64) { sb.append(hex[rng.nextInt(16)]) }
        return sb.toString()
    }

    fun extractChromeVersion(ua: String): String? =
        Regex("Chrome/([0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+)").find(ua)?.groupValues?.getOrNull(1)

    fun alignUaWithWebViewEngine(targetUa: String, realWebViewChromeVer: String?): String {
        if (targetUa.isBlank() || realWebViewChromeVer.isNullOrBlank()) return targetUa
        val realMajor = realWebViewChromeVer.substringBefore('.').toIntOrNull() ?: return targetUa
        if (realMajor < 120) return targetUa
        val lower = targetUa.lowercase()
        val isModernAndroidChrome = Regex("android 1[3-6][;)]").containsMatchIn(lower) &&
            lower.contains("chrome/") && !lower.contains("edg/")
        if (!isModernAndroidChrome) return targetUa
        return Regex("Chrome/[0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+")
            .replaceFirst(targetUa, "Chrome/$realWebViewChromeVer")
    }

    fun parseUaProfile(ua: String, identitySeed: Long = 101L): ParsedUaSpec {
        val safeUa = ua.ifBlank { MASKED_DEFAULT_UA }
        val lower = safeUa.lowercase()
        val rng = Random(identitySeed xor safeUa.hashCode().toLong())

        val chromeMatch = Regex("Chrome/([0-9]+\\.[0-9]+\\.[0-9]+\\.[0-9]+)").find(safeUa)
        val chromeFull = chromeMatch?.groupValues?.getOrNull(1) ?: "134.0.6998.135"
        val chromeMajor = chromeFull.substringBefore('.')

        val batteryLevel = ((28 + rng.nextInt(67)) / 100.0)
        val batteryCharging = rng.nextInt(10) < 3
        val batteryTimeSec = if (batteryCharging) 900 + rng.nextInt(3600) else 5400 + rng.nextInt(28800)
        val netDownlink = 4.5 + rng.nextInt(220) / 10.0
        val netRtt = listOf(50, 100, 150)[rng.nextInt(3)]
        val micId = seededHexId(rng)
        val camId = seededHexId(rng)
        val spkId = seededHexId(rng)
        val grpId = seededHexId(rng)
        val canvasDelta = (abs(rng.nextInt()) % 3) + 1
        val audioNoiseSign = if (rng.nextBoolean()) 1 else -1

        return when {
            lower.contains("iphone") || lower.contains("ipad") -> {
                val iosVer = Regex("CPU iPhone OS ([0-9_]+)").find(safeUa)
                    ?.groupValues?.getOrNull(1)?.replace('_', '.') ?: "18.4"
                val iosScreen = listOf(
                    ScreenPreset(390, 844, 3.0),
                    ScreenPreset(393, 852, 3.0),
                    ScreenPreset(402, 874, 3.0),
                    ScreenPreset(430, 932, 3.0),
                    ScreenPreset(375, 812, 3.0)
                )[rng.nextInt(5)]
                val iosRam = if (iosVer.startsWith("18") || iosVer.startsWith("17")) {
                    listOf(6, 8)[rng.nextInt(2)]
                } else {
                    4
                }
                ParsedUaSpec(
                    ua = safeUa,
                    platform = "iOS",
                    platformVersion = iosVer,
                    model = "iPhone",
                    isMobile = true,
                    chromeFullVersion = "134.0.0.0",
                    chromeMajorVersion = "134",
                    architecture = "arm",
                    bitness = 64,
                    jsPlatform = "iPhone",
                    jsVendor = "Apple Computer, Inc.",
                    hardwareConcurrency = 6,
                    deviceMemory = iosRam,
                    maxTouchPoints = 5,
                    gpuVendor = "Apple Inc.",
                    gpuRenderer = "Apple GPU",
                    gpuShortName = "Apple GPU",
                    screenWidth = iosScreen.width,
                    screenHeight = iosScreen.height,
                    devicePixelRatio = iosScreen.dpr,
                    batteryLevel = batteryLevel,
                    batteryCharging = batteryCharging,
                    batteryTimeSec = batteryTimeSec,
                    netDownlinkMbps = netDownlink,
                    netRttMs = netRtt,
                    audioMicId = micId,
                    cameraId = camId,
                    speakerId = spkId,
                    mediaGroupId = grpId,
                    canvasDelta = canvasDelta,
                    audioNoiseSign = audioNoiseSign
                )
            }
            lower.contains("windows nt") -> {
                val winVer = when {
                    lower.contains("windows nt 10.0") -> "15.0.0"
                    lower.contains("windows nt 6.1") -> "0.1.0"
                    else -> "10.0.0"
                }
                val gpu = windowsGpus[rng.nextInt(windowsGpus.size)]
                val deskRes = listOf(
                    ScreenPreset(1920, 1080, 1.0),
                    ScreenPreset(2560, 1440, 1.25),
                    ScreenPreset(1536, 864, 1.25)
                )[rng.nextInt(3)]
                ParsedUaSpec(
                    ua = safeUa,
                    platform = "Windows",
                    platformVersion = winVer,
                    model = "",
                    isMobile = false,
                    chromeFullVersion = chromeFull,
                    chromeMajorVersion = chromeMajor,
                    architecture = "x86",
                    bitness = 64,
                    jsPlatform = "Win32",
                    jsVendor = "Google Inc.",
                    hardwareConcurrency = listOf(8, 12, 16)[rng.nextInt(3)],
                    deviceMemory = 8,
                    maxTouchPoints = 0,
                    gpuVendor = gpu.vendor,
                    gpuRenderer = gpu.renderer,
                    gpuShortName = gpu.shortName,
                    screenWidth = deskRes.width,
                    screenHeight = deskRes.height,
                    devicePixelRatio = deskRes.dpr,
                    batteryLevel = 1.0,
                    batteryCharging = true,
                    batteryTimeSec = 0,
                    netDownlinkMbps = netDownlink,
                    netRttMs = netRtt,
                    audioMicId = micId,
                    cameraId = camId,
                    speakerId = spkId,
                    mediaGroupId = grpId,
                    canvasDelta = canvasDelta,
                    audioNoiseSign = audioNoiseSign
                )
            }
            lower.contains("macintosh") || lower.contains("mac os x") -> {
                val isSafari = !lower.contains("chrome/") && !lower.contains("firefox/")
                val gpu = macGpus[rng.nextInt(macGpus.size)]
                val macRes = listOf(
                    ScreenPreset(1440, 900, 2.0),
                    ScreenPreset(1512, 982, 2.0),
                    ScreenPreset(1728, 1117, 2.0)
                )[rng.nextInt(3)]
                ParsedUaSpec(
                    ua = safeUa,
                    platform = "macOS",
                    platformVersion = "15.3.0",
                    model = "",
                    isMobile = false,
                    chromeFullVersion = chromeFull,
                    chromeMajorVersion = chromeMajor,
                    architecture = "arm",
                    bitness = 64,
                    jsPlatform = "MacIntel",
                    jsVendor = if (isSafari) "Apple Computer, Inc." else "Google Inc.",
                    hardwareConcurrency = listOf(8, 10, 12)[rng.nextInt(3)],
                    deviceMemory = 8,
                    maxTouchPoints = 0,
                    gpuVendor = gpu.vendor,
                    gpuRenderer = gpu.renderer,
                    gpuShortName = gpu.shortName,
                    screenWidth = macRes.width,
                    screenHeight = macRes.height,
                    devicePixelRatio = macRes.dpr,
                    batteryLevel = batteryLevel,
                    batteryCharging = batteryCharging,
                    batteryTimeSec = batteryTimeSec,
                    netDownlinkMbps = netDownlink,
                    netRttMs = netRtt,
                    audioMicId = micId,
                    cameraId = camId,
                    speakerId = spkId,
                    mediaGroupId = grpId,
                    canvasDelta = canvasDelta,
                    audioNoiseSign = audioNoiseSign
                )
            }
            else -> {
                val androidVer = Regex("Android ([0-9.]+)").find(safeUa)
                    ?.groupValues?.getOrNull(1) ?: "15.0.0"
                val model = Regex("Android [0-9.]+;\\s*([^;)]+?)(?:\\s+Build/|\\))").find(safeUa)
                    ?.groupValues?.getOrNull(1)?.trim() ?: "SM-S938B"
                val gpu = when {
                    lower.contains("pixel") -> androidGpus.filter { it.vendor == "ARM" }.let { it[rng.nextInt(it.size)] }
                    lower.contains("sm-") -> androidGpus[rng.nextInt(androidGpus.size)]
                    else -> androidGpus.filter { it.vendor != "Samsung" }.let { it[rng.nextInt(it.size)] }
                }
                val screen = mobileScreens[rng.nextInt(mobileScreens.size)]
                val majorVer = androidVer.substringBefore('.').toIntOrNull() ?: 15
                val cores = if (majorVer <= 7) 4 else listOf(6, 8)[rng.nextInt(2)]
                val ram = when {
                    majorVer <= 6 -> 2
                    majorVer <= 10 -> 4
                    else -> listOf(4, 8)[rng.nextInt(2)]
                }
                ParsedUaSpec(
                    ua = safeUa,
                    platform = "Android",
                    platformVersion = if (androidVer.contains('.')) androidVer else "$androidVer.0.0",
                    model = model,
                    isMobile = true,
                    chromeFullVersion = chromeFull,
                    chromeMajorVersion = chromeMajor,
                    architecture = "arm",
                    bitness = 64,
                    jsPlatform = "Linux armv8l",
                    jsVendor = "Google Inc.",
                    hardwareConcurrency = cores,
                    deviceMemory = ram,
                    maxTouchPoints = 5,
                    gpuVendor = gpu.vendor,
                    gpuRenderer = gpu.renderer,
                    gpuShortName = gpu.shortName,
                    screenWidth = screen.width,
                    screenHeight = screen.height,
                    devicePixelRatio = screen.dpr,
                    batteryLevel = batteryLevel,
                    batteryCharging = batteryCharging,
                    batteryTimeSec = batteryTimeSec,
                    netDownlinkMbps = netDownlink,
                    netRttMs = netRtt,
                    audioMicId = micId,
                    cameraId = camId,
                    speakerId = spkId,
                    mediaGroupId = grpId,
                    canvasDelta = canvasDelta,
                    audioNoiseSign = audioNoiseSign
                )
            }
        }
    }

    fun summaryForSeed(userAgentString: String, identitySeed: Long): String {
        val spec = parseUaProfile(userAgentString, identitySeed)
        return "${spec.gpuShortName} • ${spec.hardwareConcurrency}C/${spec.deviceMemory}GB • ${spec.screenWidth}×${spec.screenHeight}"
    }

    fun buildUserAgentMetadata(userAgentString: String, identitySeed: Long = 101L): UserAgentMetadata {
        val spec = parseUaProfile(userAgentString, identitySeed)
        val isChromiumUa = userAgentString.contains("Chrome/", ignoreCase = true) ||
            userAgentString.contains("Edg/", ignoreCase = true)
        if (!isChromiumUa) {
            return UserAgentMetadata.Builder().build()
        }
        val brands = listOf(
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Chromium")
                .setMajorVersion(spec.chromeMajorVersion)
                .setFullVersion(spec.chromeFullVersion)
                .build(),
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Google Chrome")
                .setMajorVersion(spec.chromeMajorVersion)
                .setFullVersion(spec.chromeFullVersion)
                .build(),
            UserAgentMetadata.BrandVersion.Builder()
                .setBrand("Not-A.Brand")
                .setMajorVersion("99")
                .setFullVersion("99.0.0.0")
                .build()
        )
        return UserAgentMetadata.Builder()
            .setBrandVersionList(brands)
            .setFullVersion(spec.chromeFullVersion)
            .setPlatform(spec.platform)
            .setPlatformVersion(spec.platformVersion)
            .setArchitecture(spec.architecture)
            .setModel(spec.model)
            .setMobile(spec.isMobile)
            .setBitness(spec.bitness)
            .setWow64(false)
            .build()
    }

    data class TimezoneMeta(
        val id: String,
        val jsOffsetMinutes: Int,
        val longName: String
    )

    private fun resolveTimezoneMeta(timezoneId: String): TimezoneMeta? {
        val cleaned = timezoneId.trim()
        if (cleaned.isEmpty()) return null
        val tz = TimeZone.getTimeZone(cleaned)
        if (!cleaned.equals("GMT", ignoreCase = true) &&
            !cleaned.equals("UTC", ignoreCase = true) &&
            !tz.id.equals(cleaned, ignoreCase = true)
        ) {
            return null
        }
        val now = Date()
        val offsetMs = tz.getOffset(now.time)
        val jsOffsetMin = -(offsetMs / 60_000)
        val longName = tz.getDisplayName(tz.inDaylightTime(now), TimeZone.LONG, Locale.US)
            .ifBlank { tz.id }
        return TimezoneMeta(
            id = tz.id,
            jsOffsetMinutes = jsOffsetMin,
            longName = longName
        )
    }

    private fun jsEscape(value: String): String = value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("'", "\\'")
        .replace("\n", "")
        .replace("\r", "")

    fun buildDocumentStartScript(
        userAgentString: String,
        identitySeed: Long = 101L,
        timezoneId: String = ""
    ): String {
        val spec = parseUaProfile(userAgentString, identitySeed)
        val tzMeta = resolveTimezoneMeta(timezoneId)
        val uaEsc = jsEscape(spec.ua)
        val appVerEsc = jsEscape(spec.ua.removePrefix("Mozilla/"))
        val platEsc = jsEscape(spec.jsPlatform)
        val vendorEsc = jsEscape(spec.jsVendor)
        val chPlatformEsc = jsEscape(spec.platform)
        val chPlatVerEsc = jsEscape(spec.platformVersion)
        val chModelEsc = jsEscape(spec.model)
        val chArchEsc = jsEscape(spec.architecture)
        val chFullVerEsc = jsEscape(spec.chromeFullVersion)
        val chMajorEsc = jsEscape(spec.chromeMajorVersion)
        val gpuVendorEsc = jsEscape(spec.gpuVendor)
        val gpuRendererEsc = jsEscape(spec.gpuRenderer)
        val isIos = spec.platform == "iOS"
        val isAppleSafari = isIos || (spec.platform == "macOS" && spec.jsVendor.contains("Apple"))
        val webglVersionStr = if (isAppleSafari) "WebGL 1.0 (OpenGL ES 2.0 Metal - 88.1)" else "WebGL 1.0 (OpenGL ES 2.0 Chromium)"
        val webglGlslStr = if (isAppleSafari) "WebGL GLSL ES 1.00 (OpenGL ES GLSL ES 1.00 Metal - 88.1)" else "WebGL GLSL ES 1.00 (OpenGL ES GLSL ES 1.00 Chromium)"
        val batLevelStr = String.format(Locale.US, "%.2f", spec.batteryLevel)
        val batChargingTime = if (spec.batteryCharging) spec.batteryTimeSec.toString() else "Infinity"
        val batDischargingTime = if (spec.batteryCharging) "Infinity" else spec.batteryTimeSec.toString()
        val downlinkStr = String.format(Locale.US, "%.1f", spec.netDownlinkMbps)
        val tzIdEsc = jsEscape(tzMeta?.id.orEmpty())
        val tzOffsetMin = tzMeta?.jsOffsetMinutes ?: 0
        val tzLongEsc = jsEscape(tzMeta?.longName.orEmpty())

        return """
            (function() {
              try {
                // Mask Function.prototype.toString so patched getters/methods appear native
                const nativeFnStrings = new WeakMap();
                const origFnToString = Function.prototype.toString;
                const markNative = function(fn, fnName) {
                  if (typeof fn === 'function') {
                    nativeFnStrings.set(fn, 'function ' + (fnName || '') + '() { [native code] }');
                  }
                  return fn;
                };
                const wrappedToString = function() {
                  if (typeof this === 'function' && nativeFnStrings.has(this)) {
                    return nativeFnStrings.get(this);
                  }
                  return origFnToString.apply(this, arguments);
                };
                markNative(wrappedToString, 'toString');
                try {
                  Object.defineProperty(Function.prototype, 'toString', {
                    value: wrappedToString,
                    writable: true,
                    configurable: true
                  });
                } catch (_) {}

                const def = function(obj, prop, getter) {
                  try {
                    const g = markNative(getter, 'get ' + prop);
                    Object.defineProperty(obj, prop, { get: g, configurable: true });
                  } catch (_) {}
                };
                const navProto = Navigator.prototype;
                def(navProto, 'userAgent', () => "$uaEsc");
                def(navProto, 'appVersion', () => "$appVerEsc");
                def(navProto, 'platform', () => "$platEsc");
                def(navProto, 'vendor', () => "$vendorEsc");
                def(navProto, 'hardwareConcurrency', () => ${spec.hardwareConcurrency});
                def(navProto, 'maxTouchPoints', () => ${spec.maxTouchPoints});
                def(navProto, 'languages', () => Object.freeze(['en-US', 'en']));
                def(navProto, 'language', () => 'en-US');
                def(navProto, 'webdriver', () => false);
                def(navProto, 'doNotTrack', () => null);

                if ($isAppleSafari) {
                  // Real Safari/iOS does not expose Chrome-only APIs (window.chrome, userAgentData, deviceMemory, connection, getBattery)
                  def(window, 'chrome', () => undefined);
                  def(navProto, 'deviceMemory', () => undefined);
                  def(navProto, 'userAgentData', () => undefined);
                  def(navProto, 'connection', () => undefined);
                  try {
                    Object.defineProperty(navProto, 'getBattery', { value: undefined, configurable: true });
                  } catch (_) {}
                } else {
                  def(navProto, 'deviceMemory', () => ${spec.deviceMemory});
                  def(navProto, 'connection', () => ({
                    effectiveType: '4g',
                    rtt: ${spec.netRttMs},
                    downlink: $downlinkStr,
                    saveData: false,
                    onchange: null,
                    addEventListener: markNative(function() {}, 'addEventListener'),
                    removeEventListener: markNative(function() {}, 'removeEventListener')
                  }));

                  if (typeof navigator.getBattery === 'function') {
                    const fakeBattery = markNative(function() {
                      return Promise.resolve({
                        charging: ${spec.batteryCharging},
                        chargingTime: $batChargingTime,
                        dischargingTime: $batDischargingTime,
                        level: $batLevelStr,
                        onchargingchange: null,
                        onlevelchange: null,
                        addEventListener: markNative(function() {}, 'addEventListener'),
                        removeEventListener: markNative(function() {}, 'removeEventListener')
                      });
                    }, 'getBattery');
                    try { Object.defineProperty(navProto, 'getBattery', { value: fakeBattery, configurable: true }); } catch (_) { navigator.getBattery = fakeBattery; }
                  }

                  const spoofBrands = [
                    { brand: 'Chromium', version: '$chMajorEsc' },
                    { brand: 'Google Chrome', version: '$chMajorEsc' },
                    { brand: 'Not-A.Brand', version: '99' }
                  ];
                  const spoofUaData = {
                    brands: spoofBrands,
                    mobile: ${spec.isMobile},
                    platform: '$chPlatformEsc',
                    getHighEntropyValues: markNative(function(hints) {
                      return Promise.resolve({
                        brands: spoofBrands,
                        mobile: ${spec.isMobile},
                        platform: '$chPlatformEsc',
                        platformVersion: '$chPlatVerEsc',
                        architecture: '$chArchEsc',
                        bitness: '${spec.bitness}',
                        model: '$chModelEsc',
                        uaFullVersion: '$chFullVerEsc',
                        fullVersionList: spoofBrands.map(b => ({ brand: b.brand, version: '$chFullVerEsc' }))
                      });
                    }, 'getHighEntropyValues'),
                    toJSON: markNative(function() {
                      return { brands: spoofBrands, mobile: ${spec.isMobile}, platform: '$chPlatformEsc' };
                    }, 'toJSON')
                  };
                  def(navProto, 'userAgentData', () => spoofUaData);
                }

                // Realistic randomized screen, outer bounds, & pixel density (keep innerWidth intact for layout)
                if (typeof Screen !== 'undefined') {
                  const scrProto = Screen.prototype;
                  def(scrProto, 'width', () => ${spec.screenWidth});
                  def(scrProto, 'height', () => ${spec.screenHeight});
                  def(scrProto, 'availWidth', () => ${spec.screenWidth});
                  def(scrProto, 'availHeight', () => ${spec.screenHeight});
                  def(scrProto, 'availLeft', () => 0);
                  def(scrProto, 'availTop', () => 0);
                  def(scrProto, 'colorDepth', () => 24);
                  def(scrProto, 'pixelDepth', () => 24);
                  def(scrProto, 'orientation', () => ({
                    type: ${if (spec.isMobile) "'portrait-primary'" else "'landscape-primary'"},
                    angle: 0,
                    onchange: null,
                    lock: markNative(function() { return Promise.resolve(); }, 'lock'),
                    unlock: markNative(function() {}, 'unlock'),
                    addEventListener: markNative(function() {}, 'addEventListener'),
                    removeEventListener: markNative(function() {}, 'removeEventListener')
                  }));
                }
                def(window, 'devicePixelRatio', () => ${spec.devicePixelRatio});
                def(window, 'outerWidth', () => ${spec.screenWidth});
                def(window, 'outerHeight', () => ${spec.screenHeight});

                // Timezone spoofing matched to active IP
                const targetTzId = "$tzIdEsc";
                const targetTzOffset = $tzOffsetMin;
                const targetTzLong = "$tzLongEsc";
                if (targetTzId) {
                  try {
                    const OrigDateTimeFormat = Intl.DateTimeFormat;
                    const WrappedDateTimeFormat = function(locales, options) {
                      const hasTz = options && typeof options === 'object' && options.timeZone;
                      const merged = hasTz ? options : Object.assign({}, options || {}, { timeZone: targetTzId });
                      try {
                        return new OrigDateTimeFormat(locales, merged);
                      } catch (_) {
                        return new OrigDateTimeFormat(locales, options);
                      }
                    };
                    WrappedDateTimeFormat.prototype = OrigDateTimeFormat.prototype;
                    if (typeof OrigDateTimeFormat.supportedLocalesOf === 'function') {
                      WrappedDateTimeFormat.supportedLocalesOf = markNative(
                        OrigDateTimeFormat.supportedLocalesOf.bind(OrigDateTimeFormat),
                        'supportedLocalesOf'
                      );
                    }
                    markNative(WrappedDateTimeFormat, 'DateTimeFormat');
                    try {
                      Object.defineProperty(Intl, 'DateTimeFormat', {
                        value: WrappedDateTimeFormat,
                        writable: true,
                        configurable: true
                      });
                    } catch (_) {}

                    const OrigDate = Date;
                    const origGetTimezoneOffset = Date.prototype.getTimezoneOffset;
                    const origDateToString = Date.prototype.toString;
                    const origDateToTimeString = Date.prototype.toTimeString;
                    const origDateToDateString = Date.prototype.toDateString;
                    const origToLocaleString = Date.prototype.toLocaleString;
                    const origToLocaleDateString = Date.prototype.toLocaleDateString;
                    const origToLocaleTimeString = Date.prototype.toLocaleTimeString;

                    const pad2 = n => (n < 10 ? '0' : '') + n;
                    const days = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
                    const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
                    const absMin = Math.abs(targetTzOffset);
                    const gmtSign = targetTzOffset <= 0 ? '+' : '-';
                    const gmtStr = 'GMT' + gmtSign + pad2(Math.floor(absMin / 60)) + pad2(absMin % 60);
                    const tzSuffix = gmtStr + (targetTzLong ? ' (' + targetTzLong + ')' : '');

                    Date.prototype.getTimezoneOffset = markNative(function() {
                      if (isNaN(this.getTime())) return origGetTimezoneOffset.call(this);
                      return targetTzOffset;
                    }, 'getTimezoneOffset');

                    Date.prototype.toDateString = markNative(function() {
                      const t = this.getTime();
                      if (isNaN(t)) return origDateToDateString.call(this);
                      const s = new OrigDate(t - targetTzOffset * 60000);
                      return days[s.getUTCDay()] + ' ' + months[s.getUTCMonth()] + ' ' + pad2(s.getUTCDate()) + ' ' + s.getUTCFullYear();
                    }, 'toDateString');

                    Date.prototype.toTimeString = markNative(function() {
                      const t = this.getTime();
                      if (isNaN(t)) return origDateToTimeString.call(this);
                      const s = new OrigDate(t - targetTzOffset * 60000);
                      return pad2(s.getUTCHours()) + ':' + pad2(s.getUTCMinutes()) + ':' + pad2(s.getUTCSeconds()) + ' ' + tzSuffix;
                    }, 'toTimeString');

                    Date.prototype.toString = markNative(function() {
                      const t = this.getTime();
                      if (isNaN(t)) return origDateToString.call(this);
                      return this.toDateString() + ' ' + this.toTimeString();
                    }, 'toString');

                    Date.prototype.toLocaleString = markNative(function(locales, options) {
                      const merged = (options && options.timeZone) ? options : Object.assign({}, options || {}, { timeZone: targetTzId });
                      try { return origToLocaleString.call(this, locales || 'en-US', merged); } catch (_) { return origToLocaleString.apply(this, arguments); }
                    }, 'toLocaleString');

                    Date.prototype.toLocaleDateString = markNative(function(locales, options) {
                      const merged = (options && options.timeZone) ? options : Object.assign({}, options || {}, { timeZone: targetTzId });
                      try { return origToLocaleDateString.call(this, locales || 'en-US', merged); } catch (_) { return origToLocaleDateString.apply(this, arguments); }
                    }, 'toLocaleDateString');

                    Date.prototype.toLocaleTimeString = markNative(function(locales, options) {
                      const merged = (options && options.timeZone) ? options : Object.assign({}, options || {}, { timeZone: targetTzId });
                      try { return origToLocaleTimeString.call(this, locales || 'en-US', merged); } catch (_) { return origToLocaleTimeString.apply(this, arguments); }
                    }, 'toLocaleTimeString');
                  } catch (_) {}
                }

                // Realistic ungranted media device stubs with randomized deviceIds & block capture
                if (navigator.mediaDevices) {
                  if (typeof navigator.mediaDevices.enumerateDevices === 'function') {
                    navigator.mediaDevices.enumerateDevices = markNative(function() {
                      return Promise.resolve([
                        { deviceId: '${spec.audioMicId}', kind: 'audioinput', label: '', groupId: '${spec.mediaGroupId}', toJSON: function() { return this; } },
                        { deviceId: '${spec.cameraId}', kind: 'videoinput', label: '', groupId: '${spec.mediaGroupId}', toJSON: function() { return this; } },
                        { deviceId: '${spec.speakerId}', kind: 'audiooutput', label: '', groupId: '${spec.mediaGroupId}', toJSON: function() { return this; } }
                      ]);
                    }, 'enumerateDevices');
                  }
                  if (typeof navigator.mediaDevices.getUserMedia === 'function') {
                    navigator.mediaDevices.getUserMedia = markNative(function() {
                      return Promise.reject(new DOMException('Permission denied', 'NotAllowedError'));
                    }, 'getUserMedia');
                  }
                  if (typeof navigator.mediaDevices.getDisplayMedia === 'function') {
                    navigator.mediaDevices.getDisplayMedia = markNative(function() {
                      return Promise.reject(new DOMException('Permission denied', 'NotAllowedError'));
                    }, 'getDisplayMedia');
                  }
                }

                // Clean permission probe responses without leaking device permission state
                if (navigator.permissions && typeof navigator.permissions.query === 'function') {
                  const origPermQuery = navigator.permissions.query.bind(navigator.permissions);
                  navigator.permissions.query = markNative(function(desc) {
                    const name = desc && desc.name ? String(desc.name).toLowerCase() : '';
                    if (name === 'geolocation' || name === 'camera' || name === 'microphone') {
                      return Promise.resolve({ state: 'denied', onchange: null, addEventListener: function() {}, removeEventListener: function() {} });
                    }
                    if (name === 'notifications') {
                      return Promise.resolve({ state: 'prompt', onchange: null, addEventListener: function() {}, removeEventListener: function() {} });
                    }
                    return origPermQuery(desc);
                  }, 'query');
                }

                // Realistic spoofed WebGL GPU vendor, renderer, limits & readPixels variation
                const glMaxTex = ${if (isAppleSafari) 4096 else 16384};
                const glMaxRb = ${if (isAppleSafari) 4096 else 16384};
                const maskWebGl = function(proto) {
                  if (!proto) return;
                  if (proto.getParameter) {
                    const origParam = proto.getParameter;
                    proto.getParameter = markNative(function(param) {
                      if (param === 0x9245) return "$gpuVendorEsc";
                      if (param === 0x9246) return "$gpuRendererEsc";
                      if (param === 0x1F00) return "$gpuVendorEsc";
                      if (param === 0x1F01) return "$gpuRendererEsc";
                      if (param === 0x1F02) return "$webglVersionStr";
                      if (param === 0x8B8C) return "$webglGlslStr";
                      if (param === 0x0D33) return glMaxTex;
                      if (param === 0x84E8) return glMaxRb;
                      if (param === 0x0D3A) return new Int32Array([glMaxTex, glMaxTex]);
                      if (param === 0x846E) return new Float32Array([1, 1]);
                      return origParam.apply(this, arguments);
                    }, 'getParameter');
                  }
                  if (proto.readPixels) {
                    const origReadPixels = proto.readPixels;
                    proto.readPixels = markNative(function(x, y, width, height, format, type, pixels) {
                      const res = origReadPixels.apply(this, arguments);
                      try {
                        if (pixels && pixels.length >= 4 && typeof pixels[0] === 'number') {
                          pixels[0] = (pixels[0] + ${spec.canvasDelta}) & 255;
                        }
                      } catch (_) {}
                      return res;
                    }, 'readPixels');
                  }
                };
                if (typeof WebGLRenderingContext !== 'undefined') maskWebGl(WebGLRenderingContext.prototype);
                if (typeof WebGL2RenderingContext !== 'undefined') maskWebGl(WebGL2RenderingContext.prototype);

                // Deterministic Canvas 2D, measureText font-probe & OffscreenCanvas variation
                const perturbCanvas2d = function(canvas) {
                  try {
                    if (canvas && canvas.width > 0 && canvas.height > 0) {
                      const ctx = canvas.getContext('2d');
                      if (ctx) {
                        const px = ctx.getImageData(0, 0, 1, 1);
                        px.data[2] = (px.data[2] + ${spec.canvasDelta}) & 255;
                        ctx.putImageData(px, 0, 0);
                      }
                    }
                  } catch (_) {}
                };
                if (typeof CanvasRenderingContext2D !== 'undefined') {
                  if (CanvasRenderingContext2D.prototype.getImageData) {
                    const origGetImg = CanvasRenderingContext2D.prototype.getImageData;
                    CanvasRenderingContext2D.prototype.getImageData = markNative(function(sx, sy, sw, sh) {
                      const img = origGetImg.apply(this, arguments);
                      if (img && img.data && img.data.length >= 4) {
                        img.data[0] = (img.data[0] + ${spec.canvasDelta}) & 255;
                      }
                      return img;
                    }, 'getImageData');
                  }
                  if (CanvasRenderingContext2D.prototype.measureText) {
                    const origMeasureText = CanvasRenderingContext2D.prototype.measureText;
                    const textJitter = (${spec.canvasDelta} * 0.00013) * ${spec.audioNoiseSign};
                    CanvasRenderingContext2D.prototype.measureText = markNative(function(text) {
                      const metrics = origMeasureText.apply(this, arguments);
                      try {
                        if (metrics && typeof metrics.width === 'number') {
                          const baseW = metrics.width;
                          Object.defineProperty(metrics, 'width', {
                            get: markNative(() => baseW + textJitter, 'get width'),
                            configurable: true
                          });
                        }
                      } catch (_) {}
                      return metrics;
                    }, 'measureText');
                  }
                }
                if (typeof OffscreenCanvasRenderingContext2D !== 'undefined' && OffscreenCanvasRenderingContext2D.prototype.getImageData) {
                  const origOffGetImg = OffscreenCanvasRenderingContext2D.prototype.getImageData;
                  OffscreenCanvasRenderingContext2D.prototype.getImageData = markNative(function(sx, sy, sw, sh) {
                    const img = origOffGetImg.apply(this, arguments);
                    if (img && img.data && img.data.length >= 4) {
                      img.data[0] = (img.data[0] + ${spec.canvasDelta}) & 255;
                    }
                    return img;
                  }, 'getImageData');
                }
                if (typeof HTMLCanvasElement !== 'undefined') {
                  const origToDataUrl = HTMLCanvasElement.prototype.toDataURL;
                  HTMLCanvasElement.prototype.toDataURL = markNative(function() {
                    perturbCanvas2d(this);
                    return origToDataUrl.apply(this, arguments);
                  }, 'toDataURL');
                  if (HTMLCanvasElement.prototype.toBlob) {
                    const origToBlob = HTMLCanvasElement.prototype.toBlob;
                    HTMLCanvasElement.prototype.toBlob = markNative(function() {
                      perturbCanvas2d(this);
                      return origToBlob.apply(this, arguments);
                    }, 'toBlob');
                  }
                }

                // Mask speechSynthesis voices so Android Google/regional TTS list never leaks
                if (typeof window.speechSynthesis !== 'undefined') {
                  try {
                    const fakeVoices = ${if (isAppleSafari) {
                        "[ { name: 'Samantha', lang: 'en-US', localService: true, default: true, voiceURI: 'com.apple.ttsbundle.Samantha-compact' }, { name: 'Daniel', lang: 'en-GB', localService: true, default: false, voiceURI: 'com.apple.ttsbundle.Daniel-compact' }, { name: 'Karen', lang: 'en-AU', localService: true, default: false, voiceURI: 'com.apple.ttsbundle.Karen-compact' } ]"
                    } else {
                        "[ { name: 'English United States', lang: 'en-US', localService: true, default: true, voiceURI: 'urn:moz-tts:generic:en-US' }, { name: 'English United Kingdom', lang: 'en-GB', localService: true, default: false, voiceURI: 'urn:moz-tts:generic:en-GB' } ]"
                    }};
                    const getVoicesFn = markNative(function() { return fakeVoices; }, 'getVoices');
                    const ssProto = Object.getPrototypeOf(window.speechSynthesis);
                    if (ssProto && 'getVoices' in ssProto) {
                      Object.defineProperty(ssProto, 'getVoices', { value: getVoicesFn, configurable: true });
                    } else {
                      window.speechSynthesis.getVoices = getVoicesFn;
                    }
                  } catch (_) {}
                }

                // Deterministic AudioContext variation & latency/sampleRate masking
                const targetSampleRate = ${if (isAppleSafari) 44100 else 48000};
                const fakeLatency = 0.004 + (${spec.canvasDelta} * 0.0015);
                [window.AudioContext, window.webkitAudioContext, window.OfflineAudioContext].forEach(function(Ctor) {
                  if (!Ctor || !Ctor.prototype) return;
                  def(Ctor.prototype, 'sampleRate', () => targetSampleRate);
                  def(Ctor.prototype, 'baseLatency', () => fakeLatency);
                  def(Ctor.prototype, 'outputLatency', () => fakeLatency * 2);
                });
                if (typeof AudioBuffer !== 'undefined' && AudioBuffer.prototype.getChannelData) {
                  const origAudio = AudioBuffer.prototype.getChannelData;
                  AudioBuffer.prototype.getChannelData = markNative(function() {
                    const arr = origAudio.apply(this, arguments);
                    if (arr && arr.length > 0 && !arr.__blastPerturbed) {
                      arr[0] = arr[0] + (${spec.audioNoiseSign} * 0.0000001 * ${spec.canvasDelta});
                      try { Object.defineProperty(arr, '__blastPerturbed', { value: true }); } catch (_) {}
                    }
                    return arr;
                  }, 'getChannelData');
                }

                // Block raw Generic Sensor APIs from reading physical motion/gyroscope hardware
                ['Accelerometer', 'Gyroscope', 'Magnetometer', 'LinearAccelerationSensor', 'AbsoluteOrientationSensor', 'RelativeOrientationSensor', 'GravitySensor'].forEach(function(sensorName) {
                  if (sensorName in window) {
                    try {
                      Object.defineProperty(window, sensorName, {
                        value: markNative(function() {
                          throw new DOMException('Sensor access disabled', 'NotAllowedError');
                        }, sensorName),
                        configurable: true
                      });
                    } catch (_) {}
                  }
                });

                // Prevent WebRTC local/real IP leaks behind Free IP or Proxy
                const stripWebRtcLeak = function(ctorName) {
                  const OrigRtc = window[ctorName];
                  if (!OrigRtc) return;
                  const WrappedRtc = markNative(function(cfg, constraints) {
                    const safeCfg = Object.assign({}, cfg || {}, { iceServers: [] });
                    const pc = new OrigRtc(safeCfg, constraints);
                    if (pc && pc.createOffer) {
                      pc.createOffer = markNative(function() {
                        return Promise.reject(new DOMException('Disabled by privacy shield', 'NotAllowedError'));
                      }, 'createOffer');
                    }
                    return pc;
                  }, ctorName);
                  WrappedRtc.prototype = OrigRtc.prototype;
                  window[ctorName] = WrappedRtc;
                };
                stripWebRtcLeak('RTCPeerConnection');
                stripWebRtcLeak('webkitRTCPeerConnection');
                stripWebRtcLeak('mozRTCPeerConnection');
              } catch (_) {}
            })();
        """.trimIndent()
    }
}
