<?php

return [
    /*
    |--------------------------------------------------------------------------
    | Pre-Database Dummy Admin Credentials
    |--------------------------------------------------------------------------
    |
    | Used for authentication before the database and users table are migrated.
    |
    */
    'email' => env('ADMIN_EMAIL', 'admin@filmverse.com'),
    'password' => env('ADMIN_PASSWORD', 'password'),
    'name' => env('ADMIN_NAME', 'Admin'),
    'role' => 'Super Administrator',
];
