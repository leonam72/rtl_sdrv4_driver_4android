package leon.rtlv4_tcp_andro.core.exceptions;

import leon.rtlv4_tcp_andro.tools.StrRes;

import leon.rtlv4_tcp_andro.sdrdrivertools.R;

public class SdrException extends Exception {

    public enum err_info {
        permission_denied,
        root_required,
        no_devices_found,
        unknown_error,
        replug,
        already_running
    }

    public final static int LIBUSB_ERROR_IO = -1;
    public final static int LIBUSB_ERROR_INVALID_PARAM = -2;
    public final static int ERROR_ACCESS = -3;
    public final static int LIBUSB_ERROR_NO_DEVICE = -4;
    public final static int LIBUSB_ERROR_NOT_FOUND = -5;
    public final static int LIBUSB_ERROR_BUSY = -6;
    public final static int LIBUSB_ERROR_TIMEOUT = -7;
    public final static int LIBUSB_ERROR_OVERFLOW = -8;
    public final static int LIBUSB_ERROR_PIPE = -9;
    public final static int LIBUSB_ERROR_INTERRUPTED = -10;
    public final static int LIBUSB_ERROR_NO_MEM = -11;
    public final static int LIBUSB_ERROR_NOT_SUPPORTED = -12;
    public final static int LIBUSB_ERROR_OTHER = -99;

    public final static int EXIT_OK = 0;
    public final static int EXIT_WRONG_ARGS = 1;
    public final static int EXIT_INVALID_FD = 2;
    public final static int EXIT_NO_DEVICES = 3;
    public final static int EXIT_FAILED_TO_OPEN_DEVICE = 4;
    public final static int EXIT_CANNOT_RESTART = 5;
    public final static int EXIT_CANNOT_CLOSE = 6;
    public final static int EXIT_UNKNOWN = 7;
    public final static int EXIT_SIGNAL_CAUGHT = 8;
    public final static int EXIT_NOT_ENOUGH_POWER = 9;
    public final static int EXIT_PLATFORM_NOT_SUPPORTED = 10;

    private static final long serialVersionUID = 9112234577039075951L;
    private final int id;
    private final err_info reason;

    private static String translateToString(final int id) {
        if (id == LIBUSB_ERROR_IO) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_IO");
        } else if (id == LIBUSB_ERROR_INVALID_PARAM) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_INVALID_PARAM");
        } else if (id == ERROR_ACCESS) {
            return StrRes.get(R.string.exception_LIBUSB_ERROR_ACCESS);
        } else if (id == LIBUSB_ERROR_NO_DEVICE) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_NO_DEVICE");
        } else if (id == LIBUSB_ERROR_NOT_FOUND) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_NOT_FOUND");
        } else if (id == LIBUSB_ERROR_BUSY) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_BUSY");
        } else if (id == LIBUSB_ERROR_TIMEOUT) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_TIMEOUT");
        } else if (id == LIBUSB_ERROR_OVERFLOW) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_OVERFLOW");
        } else if (id == LIBUSB_ERROR_PIPE) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_PIPE");
        } else if (id == LIBUSB_ERROR_INTERRUPTED) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_INTERRUPTED");
        } else if (id == LIBUSB_ERROR_NO_MEM) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_NO_MEM");
        } else if (id == LIBUSB_ERROR_NOT_SUPPORTED) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_NOT_SUPPORTED");
        } else if (id == LIBUSB_ERROR_OTHER) {
            return StrRes.get(R.string.exception_LIBUSB_GENERIC, "LIBUSB_ERROR_OTHER");
        } else if (id == EXIT_OK) {
            return StrRes.get(R.string.exception_OK);
        } else if (id == EXIT_WRONG_ARGS) {
            return StrRes.get(R.string.exception_WRONG_ARGS);
        } else if (id == EXIT_INVALID_FD) {
            return StrRes.get(R.string.exception_INVALID_FD);
        } else if (id == EXIT_NO_DEVICES) {
            return StrRes.get(R.string.exception_NO_DEVICES);
        } else if (id == EXIT_FAILED_TO_OPEN_DEVICE) {
            return StrRes.get(R.string.exception_FAILED_TO_OPEN_DEVICE);
        } else if (id == EXIT_CANNOT_RESTART) {
            return StrRes.get(R.string.exception_CANNOT_RESTART);
        } else if (id == EXIT_CANNOT_CLOSE) {
            return StrRes.get(R.string.exception_CANNOT_CLOSE);
        } else if (id == EXIT_UNKNOWN) {
            return StrRes.get(R.string.exception_UNKNOWN);
        } else if (id == EXIT_SIGNAL_CAUGHT) {
            return StrRes.get(R.string.exception_SIGNAL_CAUGHT);
        } else if (id == EXIT_NOT_ENOUGH_POWER) {
            return StrRes.get(R.string.exception_NOT_ENOUGH_POWER);
        } else if (id == EXIT_PLATFORM_NOT_SUPPORTED) {
            return StrRes.get(R.string.platform_not_supported);
        } else {
            return StrRes.get(R.string.exception_DEFAULT, id);
        }
    }

    private static err_info toReason(final int id) {
        if (id == LIBUSB_ERROR_IO || id == LIBUSB_ERROR_NO_DEVICE || id == LIBUSB_ERROR_NOT_FOUND || id == LIBUSB_ERROR_TIMEOUT || id == LIBUSB_ERROR_OVERFLOW || id == LIBUSB_ERROR_NOT_SUPPORTED || id == EXIT_NO_DEVICES || id == EXIT_FAILED_TO_OPEN_DEVICE) {
            return err_info.no_devices_found;
        } else if (id == LIBUSB_ERROR_INVALID_PARAM || id == LIBUSB_ERROR_PIPE || id == LIBUSB_ERROR_INTERRUPTED || id == LIBUSB_ERROR_NO_MEM || id == LIBUSB_ERROR_OTHER || id == EXIT_WRONG_ARGS || id == EXIT_CANNOT_RESTART || id == EXIT_UNKNOWN || id == EXIT_SIGNAL_CAUGHT || id == EXIT_NOT_ENOUGH_POWER || id == EXIT_PLATFORM_NOT_SUPPORTED) {
            return err_info.unknown_error;
        } else if (id == ERROR_ACCESS || id == EXIT_INVALID_FD) {
            return err_info.permission_denied;
        } else if (id == LIBUSB_ERROR_BUSY) {
            return err_info.already_running;
        } else if (id == EXIT_CANNOT_CLOSE) {
            return err_info.replug;
        } else {
            return null;
        }
    }

    public SdrException(final int id) {
        super(translateToString(id));
        this.id = id;
        this.reason = toReason(id);
    }

    public err_info getReason() {
        return reason;
    }

    public int getId() {
        return id;
    }
}
