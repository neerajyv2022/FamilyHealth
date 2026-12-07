package com.familyhealth.data.repository

class SeedRequestException(val statusCode: Int) : Exception("Seed request failed: HTTP $statusCode")
