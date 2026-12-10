package com.ovchiyan.raritytrivia.acceptance;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.ovchiyan.raritytrivia.support.AcceptanceTest;
import com.ovchiyan.raritytrivia.support.MutableClock;
import com.ovchiyan.raritytrivia.support.TestDataReset;

/** Shared setup for every acceptance test: a fresh test seed, a reset clock, and an API client. */
@AcceptanceTest
abstract class AcceptanceTestBase {

    @LocalServerPort
    private int port;

    @Autowired
    private TestDataReset testDataReset;

    @Autowired
    protected MutableClock clock;

    protected GameApi api;

    @BeforeEach
    void resetTestData() {
        testDataReset.reset();
        api = new GameApi(port);
    }
}
