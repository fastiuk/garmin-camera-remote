package io.github.fastiuk.spusk

/** The watch may send one press twice; this keeps it from taking two photos. */
class LastPress {
    private var press: Press? = null

    /** What the watch was told about the last press, or null while it is being handled. */
    var answer: Int? = null
        private set

    fun isNew(press: Press): Boolean {
        if (press == this.press) return false
        this.press = press
        answer = null
        return true
    }

    fun answered(press: Press, code: Int) {
        if (press == this.press) answer = code
    }
}
