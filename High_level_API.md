# Authentication 
/api/v1/auth
 
### Register
**Route:** POST \<Host\>/api/v1/auth/register

**Request Body: **
```json
{
  "fullName": "Jane Doe",
  "email": "janedoe_2025@depauw.edu",
  "password_hash": "mySecurePassword123",
  "role": "STUDENT"
}
```
**Return:**
```json
{
  "status": "OK",
  "code": 201,
  "data": {
    "userId": "b8f6c1d3-4a7e-4e1b-9f61-3e2a4a5e98f7",
    "fullName": "Jane Doe",
    "role": "STUDENT"
  },
  "message": "Registration successful"
}
```

### Login - using form-url - Redirection without post response
**Route: POST \<Host\>/api/v1/auth/login**
```json
{
  "email": "johntiger_2026@depauw.edu",
  "password_hash": "mySecurePassword123"
}
```
**Return:**
```json

```

### Logout
**Route: Post \<Host\>/api/v1/auth/logout**

**Return:**
```json
{
  "status": "OK",
  "code": 200,
  "message": "Log out successfully"
}
```


# Profile creation
**Student**

**Route POST <Host>/api/v1/profile/student**
```json
{
  "gradYear": 2025,
  "major": "Computer Science",
  "aboutMe": "Aspiring software engineer interested in backend systems.",
  "careerInterest": ["Software Engineering", "Cloud Computing"],
  "linkedinProfile": "https://linkedin.com/in/janedoe",
  "resumeUrl": "https://s3.amazonaws.com/delink/resumes/janedoe_2025.pdf"
}
```
**Alumni**

**Route POST <Host>/api/v1/profile/alumni**
```json
{
  "gradYear": 2015,
  "major": "Economics",
  "aboutMe": "Currently mentoring students interested in finance and consulting.",
  "currentCompany": "Goldman Sachs",
  "jobTitle": "Vice President",
  "fieldOfExpertise": ["Finance", "Investment Banking"],
  "willingnessToHelp": ["COFFEE_CHAT", "RESUME_REVIEW"],
  "linkedinProfile": "https://linkedin.com/in/johnsmith"
}
```
**Response for both of this**

```json
{
  "status": "OK",
  "code": 200,
  "message": "Profile Updated"
}
```



Route: GET /api/v1/profile/me

**Students**
```json
{
  "status": "OK",
  "code": 200,
  "data": {
    "userId": "c5a7c23e-4b2b-4c4a-9b87-1e34f8e1a9f2",
    "email": "janedoe_2025@depauw.edu",
    "role": "STUDENT",
    "gradYear": 2025,
    "major": "Computer Science",
    "aboutMe": "Aspiring software engineer interested in cloud computing.",
    "resumeS3Key": "resumes/janedoe_2025.pdf",
    "linkedinProfile": "https://linkedin.com/in/janedoe",
    "careerInterests": ["Technology", "Software Engineering"],
    "currentCompany": null,
    "jobTitle": null,
    "fieldOfExpertise": [],
    "willingnessToHelp": []
  },
  "message": "Profile retrieved successfully"
}
```

**Alums**
```json
{
  "status": "OK",
  "code": 200,
  "data": {
    "userId": "a2e1d91f-3c41-4a6f-96b3-9f1e5dbb2e43",
    "email": "johnsmith_2015@depauw.edu",
    "role": "ALUMNI",
    "gradYear": null,
    "major": null,
    "aboutMe": null,
    "resumeS3Key": null,
    "linkedinProfile": "https://linkedin.com/in/johnsmith",
    "careerInterests": [],
    "currentCompany": "Amazon Web Services",
    "jobTitle": "Senior Cloud Architect",
    "fieldOfExpertise": ["Cloud Infrastructure", "DevOps"],
    "willingnessToHelp": ["COFFEE_CHAT", "RESUME_REVIEW"]
  },
  "message": "Profile retrieved successfully"
}
```



# Request Matching

**Request post by student**

This will update in the requests table!
Route: POST <Host>/api/v1/request
```json
{
  "requestType": "RESUME_REVIEW",
  "message": "Hello! I am a junior Computer Science major preparing for internship applications. I would greatly appreciate it if you could take a look at my resume and provide some feedback on its structure and content. Thank you for your time.",
  "resumeS3Key": "resumes/a1b2c3d4-e5f6-7890-g1h2-i3j4k5l6m7n8.pdf"
}
```

**Request get by alums**

This will retrieve from matches DB
Route GET <Host>/api/v1/alums/request
```json
{
  "id": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  "student": {
    "id": "c1d2e3f4-a5b6-7890-1234-567890abcdef",
    "fullName": "Alex Doe",
    "gradYear": 2025
  },
  "requestType": "RESUME_REVIEW",
  "message": "Hello! I am a junior Computer Science major preparing for internship applications. I would greatly appreciate it if you could take a look at my resume and provide some feedback on its structure and content. Thank you for your time.",
  "status": "PENDING",
  "createdAt": "2024-05-21T14:30:00Z"
}
```

**Request post data to matches table**
```json
{
  "matches": [
    {
      "requestId": "a1b2c3d4-e5f6-7890-g1h2-i3j4k5l6m7n8",
      "studentId": "c1d2e3f4-a5b6-7890-1234-567890abcdef",
      "alumnusId": "b9c8d7e6-f5a4-3210-fedc-ba9876543210"
    },
    {
      "requestId": "f0e9d8c7-b6a5-4321-0fed-cba987654321",
      "studentId": "d4e5f6a7-b8c9-d0e1-f2a3-b4c5d6e7f8a9",
      "alumnusId": "e8f7a6b5-c4d3-e2f1-a0b9-c8d7e6f5a4b3"
    }
  ]
}



```

