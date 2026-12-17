package com.itu4061.throwable;

public class ThrowRedirect extends Throwable {
    String path ;
    

    public ThrowRedirect( String path, String message) {
        super(message);
        this.path = path;
    }
    public ThrowRedirect(String path) {
        super();
        this.path = path;
    }
}
