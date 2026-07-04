package com.motavieirafelipe.services.links.exception;

public class InvalidLinkUrlException extends RuntimeException {

    public InvalidLinkUrlException() {
        super("Only absolute HTTP or HTTPS URLs are supported");
    }
}
