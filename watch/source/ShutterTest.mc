import Toybox.Lang;
import Toybox.Test;

(:test)
function pressIsCounted(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    return s.answer({ "id" => 7, "r" => 0 }) && s.state == Shutter.DONE && s.count == 1;
}

(:test)
function secondPressWaits(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    return s.press(7) && !s.press(8) && s.id() == 7;
}

(:test)
function closedCameraIsNotCounted(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    return s.answer({ "id" => 7, "r" => 1 }) && s.state == Shutter.NO_CAMERA && s.count == 0;
}

(:test)
function foreignMessagesAreIgnored(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    var junk = [null, "x", 5, {}, { "id" => 6, "r" => 0 }, { "id" => 7, "r" => 99 },
        { "id" => 7, "r" => -1 }, { "id" => 7, "r" => "0" }] as Array<Object?>;
    for (var i = 0; i < junk.size(); i++) {
        if (s.answer(junk[i])) {
            logger.error("accepted message " + i);
            return false;
        }
    }
    return s.state == Shutter.SENDING;
}

(:test)
function lateAnswerIsIgnored(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    s.fail(Shutter.NO_REPLY);
    return !s.answer({ "id" => 7, "r" => 0 }) && s.state == Shutter.NO_REPLY && s.count == 0;
}

(:test)
function sendErrorTellsTheReason(logger as Test.Logger) as Boolean {
    var linked = new Shutter();
    linked.press(7);
    var unlinked = new Shutter();
    unlinked.press(7);
    return linked.sendFailed(7, true) && linked.state == Shutter.SEND_FAILED
        && unlinked.sendFailed(7, false) && unlinked.state == Shutter.NO_PHONE;
}

(:test)
function lateSendErrorIsIgnored(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    s.fail(Shutter.NO_REPLY);
    s.press(8);
    return !s.sendFailed(7, true) && s.state == Shutter.SENDING
        && s.answer({ "id" => 8, "r" => 0 }) && s.count == 1;
}

(:test)
function failedSendIsRepeatedOnce(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    if (!s.repeat(7, true) || s.repeat(7, true) || s.state != Shutter.SENDING) {
        return false;
    }
    s.sendFailed(7, true);
    s.press(8);
    return s.repeat(8, true);
}

(:test)
function hopelessSendIsNotRepeated(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    if (s.repeat(7, false) || s.repeat(6, true)) {
        return false;
    }
    s.answer({ "id" => 7, "r" => 0 });
    return !s.repeat(7, true);
}

(:test)
function openedCameraIsNotAPhoto(logger as Test.Logger) as Boolean {
    var s = new Shutter();
    s.press(7);
    return s.answer({ "id" => 7, "r" => 4 }) && s.state == Shutter.OPENED && s.count == 0
        && s.press(8);
}
