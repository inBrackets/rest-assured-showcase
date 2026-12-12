package org.example.demoapi.session;

record Session(String id, String username, int visits) {

    Session visited() {
        return new Session(id, username, visits + 1);
    }
}
