import Foundation

enum FingerprintShield {
    struct Spec {
        let ua: String
        let platform: String
        let vendor: String
        let isMobile: Bool
        let isApple: Bool
        let cores: Int
        let memoryGB: Int
        let screenWidth: Int
        let screenHeight: Int
        let dpr: Double
        let gpuVendor: String
        let gpuRenderer: String
        let gpuShort: String
        let canvasDelta: Int
        let audioDelta: Double
    }

    private struct SeededRNG {
        private var state: UInt64
        init(seed: UInt64) { self.state = seed == 0 ? 101 : seed }
        mutating func nextInt(_ upper: Int) -> Int {
            state = state &* 6364136223846793005 &+ 1442695040888963407
            return Int((state >> 16) % UInt64(max(1, upper)))
        }
    }

    static func spec(for ua: String, seed: UInt64) -> Spec {
        let safeUa = ua.isEmpty ? PhoneCatalog.profiles[0].userAgent : ua
        let lower = safeUa.lowercased()
        var rng = SeededRNG(seed: seed ^ UInt64(bitPattern: Int64(safeUa.hashValue)))

        let isIOS = lower.contains("iphone") || lower.contains("ipad")
        let isMac = lower.contains("macintosh") || lower.contains("mac os x")
        let isWin = lower.contains("windows nt")

        let iosScreens = [(390, 844, 3.0), (393, 852, 3.0), (402, 874, 3.0), (430, 932, 3.0)]
        let androidScreens = [(360, 800, 3.0), (384, 854, 2.75), (412, 915, 2.625), (412, 892, 3.5)]
        let androidGpus = [
            ("Qualcomm", "Adreno (TM) 830", "Adreno 830"),
            ("Qualcomm", "Adreno (TM) 750", "Adreno 750"),
            ("Qualcomm", "Adreno (TM) 740", "Adreno 740"),
            ("ARM", "Mali-G720-Immortalis MC12", "Mali-G720"),
            ("ARM", "Mali-G715-Immortalis MC11", "Mali-G715")
        ]

        let canvasDelta = rng.nextInt(3) + 1
        let audioDelta = Double(rng.nextInt(2) == 0 ? 1 : -1) * 0.0000001 * Double(canvasDelta)

        if isIOS {
            let scr = iosScreens[rng.nextInt(iosScreens.count)]
            return Spec(
                ua: safeUa,
                platform: "iPhone",
                vendor: "Apple Computer, Inc.",
                isMobile: true,
                isApple: true,
                cores: 6,
                memoryGB: [6, 8][rng.nextInt(2)],
                screenWidth: scr.0,
                screenHeight: scr.1,
                dpr: scr.2,
                gpuVendor: "Apple Inc.",
                gpuRenderer: "Apple GPU",
                gpuShort: "Apple GPU",
                canvasDelta: canvasDelta,
                audioDelta: audioDelta
            )
        } else if isMac {
            return Spec(
                ua: safeUa,
                platform: "MacIntel",
                vendor: "Apple Computer, Inc.",
                isMobile: false,
                isApple: true,
                cores: [8, 10][rng.nextInt(2)],
                memoryGB: 8,
                screenWidth: 1512,
                screenHeight: 982,
                dpr: 2.0,
                gpuVendor: "Apple Inc.",
                gpuRenderer: "Apple M3",
                gpuShort: "Apple M3",
                canvasDelta: canvasDelta,
                audioDelta: audioDelta
            )
        } else if isWin {
            return Spec(
                ua: safeUa,
                platform: "Win32",
                vendor: "Google Inc.",
                isMobile: false,
                isApple: false,
                cores: [8, 12, 16][rng.nextInt(3)],
                memoryGB: 8,
                screenWidth: 1920,
                screenHeight: 1080,
                dpr: 1.0,
                gpuVendor: "Google Inc. (NVIDIA)",
                gpuRenderer: "ANGLE (NVIDIA, NVIDIA GeForce RTX 4060 Direct3D11 vs_5_0 ps_5_0, D3D11)",
                gpuShort: "RTX 4060",
                canvasDelta: canvasDelta,
                audioDelta: audioDelta
            )
        } else {
            let scr = androidScreens[rng.nextInt(androidScreens.count)]
            let gpu = androidGpus[rng.nextInt(androidGpus.count)]
            return Spec(
                ua: safeUa,
                platform: "Linux armv8l",
                vendor: "Google Inc.",
                isMobile: true,
                isApple: false,
                cores: [6, 8][rng.nextInt(2)],
                memoryGB: [4, 8][rng.nextInt(2)],
                screenWidth: scr.0,
                screenHeight: scr.1,
                dpr: scr.2,
                gpuVendor: gpu.0,
                gpuRenderer: gpu.1,
                gpuShort: gpu.2,
                canvasDelta: canvasDelta,
                audioDelta: audioDelta
            )
        }
    }

    static func summary(for ua: String, seed: UInt64) -> String {
        let s = spec(for: ua, seed: seed)
        return "\(s.gpuShort) • \(s.cores)C/\(s.memoryGB)GB • \(s.screenWidth)×\(s.screenHeight)"
    }

    private static func jsEscape(_ str: String) -> String {
        str.replacingOccurrences(of: "\\", with: "\\\\")
            .replacingOccurrences(of: "\"", with: "\\\"")
            .replacingOccurrences(of: "\n", with: "")
            .replacingOccurrences(of: "\r", with: "")
    }

    static func buildDocumentStartScript(ua: String, seed: UInt64) -> String {
        let s = spec(for: ua, seed: seed)
        let uaEsc = jsEscape(s.ua)
        let appVerEsc = jsEscape(s.ua.replacingOccurrences(of: "Mozilla/", with: ""))
        let platEsc = jsEscape(s.platform)
        let vendorEsc = jsEscape(s.vendor)
        let gpuVendorEsc = jsEscape(s.gpuVendor)
        let gpuRendererEsc = jsEscape(s.gpuRenderer)

        return """
        (function() {
          try {
            const def = function(obj, prop, getter) {
              try { Object.defineProperty(obj, prop, { get: getter, configurable: true }); } catch (_) {}
            };
            const nav = Navigator.prototype;
            def(nav, 'userAgent', () => "\(uaEsc)");
            def(nav, 'appVersion', () => "\(appVerEsc)");
            def(nav, 'platform', () => "\(platEsc)");
            def(nav, 'vendor', () => "\(vendorEsc)");
            def(nav, 'hardwareConcurrency', () => \(s.cores));
            def(nav, 'maxTouchPoints', () => \(s.isMobile ? 5 : 0));
            def(nav, 'webdriver', () => false);
            def(nav, 'doNotTrack', () => null);
            if (\(s.isApple ? "true" : "false")) {
              def(nav, 'deviceMemory', () => undefined);
            } else {
              def(nav, 'deviceMemory', () => \(s.memoryGB));
            }
            if (typeof Screen !== 'undefined') {
              const scr = Screen.prototype;
              def(scr, 'width', () => \(s.screenWidth));
              def(scr, 'height', () => \(s.screenHeight));
              def(scr, 'availWidth', () => \(s.screenWidth));
              def(scr, 'availHeight', () => \(s.screenHeight));
            }
            def(window, 'devicePixelRatio', () => \(s.dpr));

            const maskWebGL = function(proto) {
              if (!proto || !proto.getParameter) return;
              const orig = proto.getParameter;
              proto.getParameter = function(param) {
                if (param === 0x9245 || param === 0x1F00) return "\(gpuVendorEsc)";
                if (param === 0x9246 || param === 0x1F01) return "\(gpuRendererEsc)";
                return orig.apply(this, arguments);
              };
            };
            if (typeof WebGLRenderingContext !== 'undefined') maskWebGL(WebGLRenderingContext.prototype);
            if (typeof WebGL2RenderingContext !== 'undefined') maskWebGL(WebGL2RenderingContext.prototype);

            if (typeof CanvasRenderingContext2D !== 'undefined' && CanvasRenderingContext2D.prototype.getImageData) {
              const origImg = CanvasRenderingContext2D.prototype.getImageData;
              CanvasRenderingContext2D.prototype.getImageData = function() {
                const img = origImg.apply(this, arguments);
                if (img && img.data && img.data.length >= 4) {
                  img.data[0] = (img.data[0] + \(s.canvasDelta)) & 255;
                }
                return img;
              };
            }
            if (typeof AudioBuffer !== 'undefined' && AudioBuffer.prototype.getChannelData) {
              const origAudio = AudioBuffer.prototype.getChannelData;
              AudioBuffer.prototype.getChannelData = function() {
                const arr = origAudio.apply(this, arguments);
                if (arr && arr.length > 0 && !arr.__smartPerturbed) {
                  arr[0] = arr[0] + \(s.audioDelta);
                  try { Object.defineProperty(arr, '__smartPerturbed', { value: true }); } catch (_) {}
                }
                return arr;
              };
            }
          } catch (_) {}
        })();
        """
    }
}
