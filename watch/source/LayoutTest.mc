import Toybox.Graphics;
import Toybox.Lang;
import Toybox.Test;
import Toybox.WatchUi;

(:test)
function everyTextFits(logger as Test.Logger) as Boolean {
    var options = { :width => 20, :height => 20 };
    var dc = null as Dc?;
    if (Graphics has :createBufferedBitmap) {
        dc = (Graphics.createBufferedBitmap(options).get() as BufferedBitmap).getDc();
    } else if (Graphics has :BufferedBitmap) {
        dc = new Graphics.BufferedBitmap(options).getDc();
    }
    if (dc == null) {
        logger.debug("this watch cannot measure text in a test");
        return true;
    }
    var layout = new Layout();
    var texts = [Rez.Strings.Ready, Rez.Strings.ReadyTouch, Rez.Strings.Sending, Rez.Strings.Done,
        Rez.Strings.NoCamera, Rez.Strings.NoButton, Rez.Strings.Stale, Rez.Strings.NoReply,
        Rez.Strings.NoPhone, Rez.Strings.SendFailed, Rez.Strings.Opened] as Array<ResourceId>;
    var ok = true;
    for (var i = 0; i < texts.size(); i++) {
        var text = WatchUi.loadResource(texts[i]) as String;
        var font = layout.font(dc, text);
        var top = layout.textY - (dc.getTextDimensions(text, font) as [Number, Number])[1] / 2;
        var count = layout.countY + Graphics.getFontAscent(Graphics.FONT_MEDIUM) / 2;
        if (!layout.fits(dc, text, font) || top < count) {
            logger.error("does not fit: " + text);
            ok = false;
        }
    }
    return ok;
}
