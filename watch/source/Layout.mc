import Toybox.Graphics;
import Toybox.Lang;
import Toybox.System;
import Toybox.WatchUi;

// Where things go on the screen: watches differ in size, shape and fonts. The camera and the number
// of shutter presses are at the top, side by side; Instinct watches have a small round window
// there, the camera goes into it. The text is below them.
class Layout {
    public var width as Number;
    public var height as Number;
    public var textY as Number;
    // The middles of the camera and of the number.
    public var iconX as Number;
    public var countX as Number;
    public var topY as Number;
    public var countFont as FontDefinition;
    private var _round as Boolean;
    // The text starts below this line.
    private var _topEnd as Number;

    // The number is an empty text while there is none.
    function initialize(dc as Dc, icon as BitmapResource, count as String) {
        var settings = System.getDeviceSettings();
        width = settings.screenWidth;
        height = settings.screenHeight;
        _round = settings.screenShape == System.SCREEN_SHAPE_ROUND
            || settings.screenShape == System.SCREEN_SHAPE_SEMI_ROUND;
        var box = (WatchUi has :getSubscreen) ? WatchUi.getSubscreen() : null;
        countFont = box != null ? Graphics.FONT_NUMBER_MEDIUM : Graphics.FONT_MEDIUM;
        var countWidth = dc.getTextWidthInPixels(count, countFont);
        if (box != null) {
            iconX = (box.x as Number) + (box.width as Number) / 2;
            topY = (box.y as Number) + (box.height as Number) / 2;
            countX = (box.x as Number) / 2;
            textY = height * 5 / 8;
        } else {
            var gap = countWidth > 0 ? width / 30 : 0;
            var left = (width - icon.getWidth() - gap - countWidth) / 2;
            iconX = left + icon.getWidth() / 2;
            countX = left + icon.getWidth() + gap + countWidth / 2;
            topY = height / 5;
            textY = height * 23 / 40;
        }
        // Digits do not go below the line of the letters.
        var countHeight = Graphics.getFontAscent(countFont);
        _topEnd = topY + (icon.getHeight() > countHeight ? icon.getHeight() : countHeight) / 2;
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
        return top >= _topEnd && isOnScreen(size[0], top, top + size[1]);
    }

    // Whether something of this width, centred, is wholly on the screen.
    public function isOnScreen(wide as Number, top as Number, bottom as Number) as Boolean {
        if (wide > width || top < 0 || bottom > height) {
            return false;
        }
        if (!_round) {
            return true;
        }
        // The corner farthest from the middle has to be inside the circle.
        var x = wide / 2;
        var y = height / 2 - top;
        if (bottom - height / 2 > y) {
            y = bottom - height / 2;
        }
        return x * x + y * y <= width * width / 4;
    }
}
