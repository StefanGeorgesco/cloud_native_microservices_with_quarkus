// create db
db = db.getSiblingDB("logins");

// create collection
db.createCollection("logins-timed",
    {
        "timeseries": {
            "timeField": "expiresAt"
        },
        expireAfterSeconds: 10
    });
