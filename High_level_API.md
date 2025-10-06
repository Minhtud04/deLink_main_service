# Authentication 
/api/v1/auth
 
### Register
**Route:** POST \<Host\>/api/v1/auth/register

**Request Body: **
```json
{
  "fullName": "Jane Doe",
  "email": "janedoe_2025@depauw.edu",
  "password": "mySecurePassword123",
  "role": "STUDENT"
}
```
**Return:**
```json
{
  "status": "OK",
  "code": 201,  
  "userId": "d4e5f6a7-b8c9-d0e1-f2a3-b4c5d6e7f8a9",
  "message": "Registration successful. Please complete your profile."
}
```

### Login
**Route: POST \<Host\>/api/v1/auth/login**
```json
{
  "email": "johntiger_2026@depauw.edu",
  "password": "mySecurePassword123"
}
```
**Return:**
```json
{
  "status": "OK",
  "code": 200,  
  "userId": "d4e5f6a7-b8c9-d0e1-f2a3-b4c5d6e7f8a9",
  "message": "Registration successful. Please complete your profile."
}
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
  "gradYear": 2026,
  "major": "Computer Science",
  "aboutMe": "A passionate student interested in software engineering and cloud technologies. Eager to connect with alumni in the field.",
  "careerInterest": "Backend Development, DevOps",
  "fiveYearImagination": "Working as a senior software engineer at a top tech company, leading a team.",
  "linkedinProfile": "https://www.linkedin.com/in/johntiger/"
}
```
**Alumni**

**Route POST <Host>/api/v1/profile/alumni**
```json
{
  "gradYear": 2015,
  "major": "Economics",
  "aboutMe": "Experienced project manager helping students navigate their careers. Currently at Google.",
  "currentCompany": "Google",
  "jobTitle": "Technical Project Manager",
  "fieldOfExpertise": [
    "Project Management",
    "Cloud Computing",
    "Agile Methodologies"
  ],
  "willingnessToHelp": [
    "RESUME_REVIEWS",
    "COFFEE_CHAT"
  ],
  "linkedinProfile": "https://www.linkedin.com/in/janedoealumni/"
}
```

**Get my profile by student & alums** - dont know if we should have get public profile?

Route: GET /api/v1/profile/me

**Students**
```json
{
  "id": "c1d2e3f4-a5b6-7890-1234-567890abcdef",
  "email": "john.tiger@depauw.edu",
  "fullName": "John Tiger",
  "role": "STUDENT",
  "gradYear": 2026,
  "major": "Computer Science",
  "aboutMe": "A passionate student interested in software engineering and cloud technologies. Eager to connect with alumni in the field.",
  "careerInterests": [
    "Backend Development",
    "DevOps"
  ],
  "linkedinProfile": "https://www.linkedin.com/in/johntiger/",
  "resumeS3Key": "resumes/student-uuid/resume_v2.pdf"
}
```

**Alums**
```json
{
"id": "b9c8d7e6-f5a4-3210-fedc-ba9876543210",
"email": "jane.doealumni@depauw.edu",
"fullName": "Jane Doe",
"role": "ALUMNI",
"linkedinProfile": "https://www.linkedin.com/in/janedoealumni/",
"gradYear": 2015,
"major": "Economics",
"aboutMe": "Experienced project manager helping students navigate their careers. Currently at Google.",
"currentCompany": "Google",
"jobTitle": "Technical Project Manager",
"fieldsOfExpertise": [
"Project Management",
"Cloud Computing",
"Agile Methodologies"
],
"willingnessToHelp": [
"RESUME_REVIEW",
"COFFEE_CHAT"
]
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

