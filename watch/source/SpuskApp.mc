import Toybox.Application;
import Toybox.Lang;
import Toybox.WatchUi;

class SpuskApp extends Application.AppBase {
    function initialize() {
        AppBase.initialize();
    }

    function getInitialView() as [Views] or [Views, InputDelegates] {
        var view = new MainView();
        return [view, new MainDelegate(view)];
    }
}
