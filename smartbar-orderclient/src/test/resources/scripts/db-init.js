// create db
db = db.getSiblingDB("smartbar-oc");

// create collections
db.createCollection("logins-timed",
    {
        "timeseries": {
            "timeField": "expiresAt"
        },
        expireAfterSeconds: 10
    });

db.createCollection("orders");