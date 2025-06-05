package fr.cgi.learninghub.flashquizz.constant;

public class Tenant {

    private Tenant(){}

    public static final String BEARER_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String ISSUER_CLAIM = "iss";
    public static final String TENANTID = "tenantId";
    public static final String TENANT_DEFAULT = "localhost"; // "default"
    public static final String TENANT_ORIGIN = "origin";

}
