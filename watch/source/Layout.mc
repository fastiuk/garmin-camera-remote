import Toybox.Graphics;
import Toybox.Lang;
import Toybox.System;
import Toybox.WatchUi;

// Where things go on the screen: watches differ in size, shape and fonts.
class Layout {
    public var width as Number;
    public var height as Number;
    public var hasWindow as Boolean = false;
    public var textY as Number;
    public var countX as Number;
    public var countY as Number;
    private var _round as Boolean;

    function initialize() {
        var settings = System.getDeviceSettings();
        width = settings.screenWidth;
        height = settings.screenHeight;
        _round = settings.screenShape == System.SCREEN_SHAPE_ROUND
            || settings.screenShape == System.SCREEN_SHAPE_SEMI_ROUND;
        textY = height * 11 / 20;
        countX = width / 2;
        countY = height * 3 / 20;
        // The small round window of Instinct watches.
        var box = (WatchUi has :getSubscreen) ? WatchUi.getSubscreen() : null;
        if (box != null) {
            hasWindow = true;
            textY = height * 5 / 8;
            countX = (box.x as Number) + (box.width as Number) / 2;
            countY = (box.y as Number) + (box.height as Number) / 2;
        }
    }

    // The largest font that keeps the whole text on the screen.
    public function font(dc as Dc, text as String) as FontDefinition {
        var fonts = [Graphics.FONT_SMALL, Graphics.FONT_TINY] as Array<FontDefinition>;
        for (var i = 0; i < fonts.size(); i++) {
            if (fits(dc, text, fonts[i])) {
                return fonts[i];
            }
        }
        return Graphics.FONT_XTINY;
    }

    public function fits(dc as Dc, text as String, font as FontDefinition) as Boolean {
        var size = dc.getTextDimensions(text, font) as [Number, Number];
        var top = textY - size[1] / 2;
        var bottom = textY + size[1] / 2;
        if (size[0] > width || top < 0 || bottom > height) {
            return false;
        }
        if (!_round) {
            return true;
        }
        // The corner farthest from the middle has to be inside the circle.
        var x = size[0] / 2;
        var y = height / 2 - top;
        if (bottom - height / 2 > y) {
            y = bottom - height / 2;
        }
        return x * x + y * y <= width * width / 4;
    }
}
