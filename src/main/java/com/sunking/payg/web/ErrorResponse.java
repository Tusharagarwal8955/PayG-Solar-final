package com.sunking.payg.web;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String error, String message) {

}
