package com.imechanic.back_project.common.exception;

/** Falló el almacenamiento de un archivo (disco o Cloudinary). HTTP 500 sin detalles internos. */
public class MediaStorageException extends RuntimeException {

    public MediaStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
