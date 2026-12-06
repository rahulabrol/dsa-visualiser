// Draws the Visualiser app icon as PNGs for the places that can't use the Android vector:
// old Android launchers (API 24-25), iOS and the web. Same shapes as
// composeApp/src/androidMain/res/drawable/ic_launcher_{background,foreground}.xml.
//
// Run from the repo root:  swift tools/icon/render-icons.swift
import CoreGraphics
import Foundation
import ImageIO
import UniformTypeIdentifiers

// Geometry in the Android adaptive-icon canvas (108 x 108). Launchers show the centre 72.
let canvas: CGFloat = 108
let visible = CGRect(x: 18, y: 18, width: 72, height: 72)

func color(_ hex: UInt32) -> CGColor {
    CGColor(
        srgbRed: CGFloat((hex >> 16) & 0xFF) / 255,
        green: CGFloat((hex >> 8) & 0xFF) / 255,
        blue: CGFloat(hex & 0xFF) / 255,
        alpha: 1
    )
}

let background = color(0xFFFFFF)
let ink = color(0x1F5FAF) // brand primary; the whole mark is this one colour

enum Mask { case none, rounded, circle }

/// Draws the visible part of the icon into a [size] x [size] PNG at [path].
func render(_ path: String, size: Int, mask: Mask, opaque: Bool = false) {
    let s = CGFloat(size)
    let ctx = CGContext(
        data: nil, width: size, height: size, bitsPerComponent: 8, bytesPerRow: 0,
        space: CGColorSpace(name: CGColorSpace.sRGB)!,
        bitmapInfo: opaque ? CGImageAlphaInfo.noneSkipLast.rawValue : CGImageAlphaInfo.premultipliedLast.rawValue
    )!
    // Flip to top-left origin like the Android vector, then map the visible 72 units to the image.
    ctx.translateBy(x: 0, y: s)
    ctx.scaleBy(x: 1, y: -1)
    let k = s / visible.width
    ctx.scaleBy(x: k, y: k)
    ctx.translateBy(x: -visible.minX, y: -visible.minY)

    switch mask {
    case .none: break
    case .rounded: ctx.addPath(CGPath(roundedRect: visible, cornerWidth: 16, cornerHeight: 16, transform: nil)); ctx.clip()
    case .circle: ctx.addEllipse(in: visible); ctx.clip()
    }

    ctx.setFillColor(background)
    ctx.fill(CGRect(x: 0, y: 0, width: canvas, height: canvas))

    // The path so far: one thick, round-ended stroke (the left arm of the V).
    ctx.setStrokeColor(ink)
    ctx.setLineWidth(13)
    ctx.setLineCap(.round)
    ctx.move(to: CGPoint(x: 38, y: 37))
    ctx.addLine(to: CGPoint(x: 54, y: 69))
    ctx.strokePath()

    // The steps ahead (two small dots) and the current step (the big dot) form the right arm.
    func dot(_ x: CGFloat, _ y: CGFloat, _ r: CGFloat) {
        ctx.setFillColor(ink)
        ctx.fillEllipse(in: CGRect(x: x - r, y: y - r, width: 2 * r, height: 2 * r))
    }
    dot(60, 58.5, 3)
    dot(64.3, 50.5, 3.6)
    dot(72, 38, 9)

    let url = URL(fileURLWithPath: path)
    try! FileManager.default.createDirectory(at: url.deletingLastPathComponent(), withIntermediateDirectories: true)
    let dest = CGImageDestinationCreateWithURL(url as CFURL, UTType.png.identifier as CFString, 1, nil)!
    CGImageDestinationAddImage(dest, ctx.makeImage()!, nil)
    precondition(CGImageDestinationFinalize(dest), "could not write \(path)")
    print("wrote \(path) (\(size)px)")
}

let res = "composeApp/src/androidMain/res"
for (density, px) in [("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)] {
    render("\(res)/mipmap-\(density)/ic_launcher.png", size: px, mask: .rounded)
    render("\(res)/mipmap-\(density)/ic_launcher_round.png", size: px, mask: .circle)
}
// iOS masks the icon itself and rejects transparency.
render("iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png", size: 1024, mask: .none, opaque: true)
// Web: browser tab and home-screen icons.
let web = "composeApp/src/webMain/resources"
render("\(web)/favicon-32.png", size: 32, mask: .rounded)
render("\(web)/apple-touch-icon.png", size: 180, mask: .none, opaque: true)
render("\(web)/icon-512.png", size: 512, mask: .rounded)
// README logo.
render("docs/images/logo.png", size: 256, mask: .rounded)
