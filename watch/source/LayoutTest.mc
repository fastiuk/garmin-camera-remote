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
    var icon = WatchUi.loadResource(Rez.Drawables.LauncherIcon) as BitmapResource;
    var layout = new Layout(dc, icon, "888");
    var texts = [Rez.Strings.Ready, Rez.Strings.ReadyTouch, Rez.Strings.Sending, Rez.Strings.Done,
        Rez.Strings.NoCamera, Rez.Strings.NoButton, Rez.Strings.Stale, Rez.Strings.NoReply,
        Rez.Strings.NoPhone, Rez.Strings.SendFailed, Rez.Strings.Opened] as Array<ResourceId>;
    var ok = true;
    for (var i = 0; i < texts.size(); i++) {
        var text = WatchUi.loadResource(texts[i]) as String;
        var font = layout.font(dc, text);
        if (!layout.fits(dc, text, font)) {
            logger.error("does not fit: " + text);
            ok = false;
        }
    }
    // The camera and the number, side by side or the camera in a window of its own.
    var half = icon.getHeight() / 2;
    var box = (WatchUi has :getSubscreen) ? WatchUi.getSubscreen() : null;
    if (box != null) {
        if (dc.getTextWidthInPixels("888", layout.countFont) > (box.x as Number)) {
            logger.error("does not fit: number");
            ok = false;
        }
    } else {
        var left = layout.iconX - icon.getWidth() / 2;
        if (!layout.isOnScreen(layout.width - 2 * left, layout.topY - half, layout.topY + half)) {
            logger.error("does not fit: camera and number");
            ok = false;
        }
    }
    return ok;
}
