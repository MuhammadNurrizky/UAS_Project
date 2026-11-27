package com.uasscheduleai.scheduleai.exception;

public class AiUnavailableException extends RuntimeException {
    public AiUnavailableException() { super("Layanan AI sedang tidak tersedia. Silakan coba kembali."); }
}
