import Toybox.Attention;
import Toybox.Communications;
import Toybox.Graphics;
import Toybox.Lang;
import Toybox.System;
import Toybox.Time;
import Toybox.Timer;
import Toybox.WatchUi;

class MainView extends WatchUi.View {
    private const REPLY_TIMEOUT = 8000;

    private var _shutter as Shutter = new Shutter();
    private var _timer as Timer.Timer = new Timer.Timer();
    private var _pressed as Number = 0;
    private var _icon as BitmapResource;

    function initialize() {
        View.initialize();
        _icon = WatchUi.loadResource(Rez.Drawables.LauncherIcon) as BitmapResource;
        Communications.registerForPhoneAppMessages(method(:onPhone));
    }

    function shoot() as Void {
        if (!_shutter.press(System.getTimer())) {
            return;
        }
        if (!System.getDeviceSettings().phoneConnected) {
            finish(_shutter.fail(Shutter.NO_PHONE));
            return;
        }
        _pressed = Time.now().value();
        send();
        WatchUi.requestUpdate();
    }

    // The time lets the phone drop a press that was stuck on the way. A repeated press keeps its
    // number and time, so the phone does not take a second photo.
    private function send() as Void {
        _timer.stop();
        _timer.start(method(:onTimeout), REPLY_TIMEOUT, false);
        Communications.transmit({ "id" => _shutter.id(), "t" => _pressed }, null,
            new SendListener(self, _shutter.id()));
    }

    function onPhone(msg as Communications.PhoneAppMessage) as Void {
        finish(_shutter.answer(msg.data as Object?));
    }

    function onSendError(id as Number) as Void {
        var connected = System.getDeviceSettings().phoneConnected;
        if (_shutter.repeat(id, connected)) {
            send();
            return;
        }
        finish(_shutter.sendFailed(id, connected));
    }

    function onTimeout() as Void {
        finish(_shutter.fail(Shutter.NO_REPLY));
    }

    private function finish(changed as Boolean) as Void {
        if (!changed) {
            return;
        }
        _timer.stop();
        var ok = _shutter.state == Shutter.DONE;
        if (!(Attention has :vibrate)) {
            WatchUi.requestUpdate();
            return;
        }
        Attention.vibrate(ok
            ? [new Attention.VibeProfile(75, 150)]
            : [new Attention.VibeProfile(75, 150), new Attention.VibeProfile(0, 150),
               new Attention.VibeProfile(75, 150)]);
        WatchUi.requestUpdate();
    }

    function onUpdate(dc as Dc) as Void {
        dc.setColor(Graphics.COLOR_WHITE, Graphics.COLOR_BLACK);
        dc.clear();
        dc.setColor(Graphics.COLOR_WHITE, Graphics.COLOR_TRANSPARENT);
        var centre = Graphics.TEXT_JUSTIFY_CENTER | Graphics.TEXT_JUSTIFY_VCENTER;
        // Shutter presses since the app was opened.
        var count = _shutter.count > 0 ? _shutter.count.toString() : "";
        var layout = new Layout(dc, _icon, count);
        dc.drawBitmap(layout.iconX - _icon.getWidth() / 2, layout.topY - _icon.getHeight() / 2,
            _icon);
        dc.drawText(layout.countX, layout.topY, layout.countFont, count, centre);
        var message = WatchUi.loadResource(text()) as String;
        dc.drawText(layout.width / 2, layout.textY, layout.font(dc, message), message, centre);
    }

    private function text() as ResourceId {
        switch (_shutter.state) {
            case Shutter.SENDING: return Rez.Strings.Sending;
            case Shutter.DONE: return Rez.Strings.Done;
            case Shutter.NO_CAMERA: return Rez.Strings.NoCamera;
            case Shutter.NO_BUTTON: return Rez.Strings.NoButton;
            case Shutter.STALE: return Rez.Strings.Stale;
            case Shutter.NO_REPLY: return Rez.Strings.NoReply;
            case Shutter.NO_PHONE: return Rez.Strings.NoPhone;
            case Shutter.SEND_FAILED: return Rez.Strings.SendFailed;
            case Shutter.OPENED: return Rez.Strings.Opened;
        }
        return System.getDeviceSettings().isTouchScreen ? Rez.Strings.ReadyTouch : Rez.Strings.Ready;
    }
}

class SendListener extends Communications.ConnectionListener {
    private var _view as MainView;
    private var _id as Number;

    function initialize(view as MainView, id as Number) {
        ConnectionListener.initialize();
        _view = view;
        _id = id;
    }

    // Delivered to Garmin Connect; the answer of the phone app comes separately.
    function onComplete() as Void {
    }

    function onError() as Void {
        _view.onSendError(_id);
    }
}

class MainDelegate extends WatchUi.BehaviorDelegate {
    private var _view as MainView;

    function initialize(view as MainView) {
        BehaviorDelegate.initialize();
        _view = view;
    }

    function onSelect() as Boolean {
        _view.shoot();
        return true;
    }
}
