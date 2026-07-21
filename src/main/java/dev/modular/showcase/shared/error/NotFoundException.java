package dev.modular.showcase.shared.error;

public final class NotFoundException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(message);
    }
}
