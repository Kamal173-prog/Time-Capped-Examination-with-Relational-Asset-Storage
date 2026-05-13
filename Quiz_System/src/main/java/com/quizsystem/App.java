package com.quizsystem;

import com.quizsystem.security.SessionManager;
import com.quizsystem.store.DataStore;
import com.quizsystem.store.FileStorageService;
import com.quizsystem.web.ApiServer;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        DataStore dataStore = DataStore.seeded();
        SessionManager sessions = new SessionManager();
        FileStorageService files = new FileStorageService("uploads");
        ApiServer server = new ApiServer(port, dataStore, sessions, files);

        server.start();
        System.out.printf("Quiz system running at http://localhost:%d/%n", port);
        new java.util.concurrent.CountDownLatch(1).await();
    }
}
