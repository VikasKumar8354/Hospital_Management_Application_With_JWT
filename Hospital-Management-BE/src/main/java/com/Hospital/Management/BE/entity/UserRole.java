package com.Hospital.Management.BE.entity;

public enum UserRole {

    ADMIN,        //( Full access , approve doctors)
    MINI_ADMIN,   // Limited admin (Create All Users, view users)
    DOCTOR,
    PATIENT,
    STAFF
}
