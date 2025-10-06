# Checkpoint 2:
•	Profile and Request Forms: I will navigate through the application to demonstrate the forms for creating user profiles (for both students and alumni). I will then show a logged-in student filling out and submitting a "Quick Coffee Chat" request. I will confirm its success by showing the newly created request associated with that student in the database

•	Algorithms: I will demonstrate the algorithms in a raw way, giving the input and showing the output, but no integration in the system.

Breakdown:
1. Request creation API
2. User info creation API
3. 

## 10/3

### Task today:
1. Current state check: 10min
    - Check Endpoint that already works - Authentication API
    - Check High level API sticked with that Endpoint
2. Update High level API with upcoming API
    - Request creation API
    - User info creation API
    - Code if still have time

### Done:
**Revising System Design, here are the data processing route:**
1. Student sent request for request matching -> store this request in request DB table -> Need one API for this
2. Lambda need to get requests & alums to process -> need 1 schedule Service to send stuff into request Queue
3. Lambda process -> store in matching DB table -> need 1 service to read from the queue
4. Alums GET from matching table -> need 1 endpoint to give answer for Alums

**Let's focus on creating Profile first**
- API contract done
- DTO for profile creation request for students/alums
- DTO for profile GET from both
- Done with API interface in Controller - need to do logic on Service layer?

**Decision making: different creation route for student/alums, but same GET route**
- Create authorization for student/alums by implementing UserDetails (UserPrincipal) & ultilize Spring Boot Security
- Different POST route to create profile for Student/Alums
- Same GET route



**Job to do:**
1. Done implementation of profile route
2. Write Service class 
3. Test?


## 10/6

### Current State:
1. Mis-match between AlumniProfile models & RequestDTO
   - Need to fix this first: re-check what should I need for AlumniProfile & StudentProfile & What I need in RequestDTO
   - Re-fix highlevel API structure, then fix the DTO

2. 