package dev.modular.showcase.shared.error;

public final class ConflictException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public ConflictException(String message) {
        super(message);
    }
}
