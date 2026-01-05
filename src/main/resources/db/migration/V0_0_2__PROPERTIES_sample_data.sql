INSERT INTO `PROPERTIES`
    (id, PROP_KEY, VALUE, APPLICATION, PROFILE, LABEL, CREATED_ON)
VALUES
    (1,'configA','Config A','java-demo-app','dev','main', now()),
    (2,'configB','Config B - Dev','java-demo-app','dev','main', now()),
    (3,'configC','Config C - Default1','java-demo-app',NULL,'main', now());
