import Toybox.Lang;

// State of one shutter press. No radio and no screen here, so it can be tested.
class Shutter {
    enum State {
        READY,
        SENDING,
        DONE,
        NO_CAMERA,
        NO_BUTTON,
        STALE,
        NO_REPLY,
        NO_PHONE,
        SEND_FAILED,
        OPENED
    }

    // Answer codes of the phone app, see ShutterService.kt.
    private const ANSWERS = [DONE, NO_CAMERA, NO_BUTTON, STALE, OPENED] as Array<State>;

    public var state as State = READY;
    public var count as Number = 0;
    private var _id as Number = 0;
    private var _repeated as Boolean = false;

    // Returns false while the previous press is still waiting for its answer.
    public function press(id as Number) as Boolean {
        if (state == SENDING) {
            return false;
        }
        _id = id;
        _repeated = false;
        state = SENDING;
        return true;
    }

    public function id() as Number {
        return _id;
    }

    // Takes a message from the phone; returns false if it is not the answer we wait for.
    public function answer(data as Object?) as Boolean {
        if (state != SENDING || !(data instanceof Dictionary)) {
            return false;
        }
        var id = data["id"];
        var code = data["r"];
        if (!(id instanceof Number) || !(code instanceof Number)) {
            return false;
        }
        if (id != _id || code < 0 || code >= ANSWERS.size()) {
            return false;
        }
        state = ANSWERS[code];
        if (state == DONE) {
            count++;
        }
        return true;
    }

    // A failed send is worth one more try, unless there is no phone to send to.
    public function repeat(id as Number, connected as Boolean) as Boolean {
        if (state != SENDING || id != _id || !connected || _repeated) {
            return false;
        }
        _repeated = true;
        return true;
    }

    // An error of an earlier press can come late; it must not spoil the current one.
    public function sendFailed(id as Number, connected as Boolean) as Boolean {
        return id == _id && fail(connected ? SEND_FAILED : NO_PHONE);
    }

    public function fail(reason as State) as Boolean {
        if (state != SENDING) {
            return false;
        }
        state = reason;
        return true;
    }
}
