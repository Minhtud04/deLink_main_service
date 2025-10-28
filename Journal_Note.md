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

1. Fully Complete Profile API:

   - Fix DTO mis-match - move linkedinURl down to Profile
   - Handle Service level with:
     - Mapper function helper
     - Handle CareerField before storing Profile: Create + Store via Repository first?
     - MapId - duo mapping handle (User store Profiles and via versa)
   
   - GET profile using factory design pattern to decide parsing between Alumni/Student profile

2. Do UserPrincipal storing email, id, Role for storing session & checking in Service


3. Try Vibe code the FE:
Idea of the Vibe code:  

   1. Separate Folder: AuthPage - ProfilePage
   2. Force mandatory for all fields in Profile
   3. For Resume -> just leave as a form
   4. Also need to test Authentication & UserPrincipal
 -> Prolly need to create a careful file for this then

4. Try to create a command prompt file for auto-deploy frontend stuff from /Downloads -> Still not work then...


### Job tomorrow?
1. Vibe code FE to send stuff to BE
2. Code API for Request sent - should be easy? Refer from 10/3. Here are all APIs that I should focus on:
   - API handling request matching from student request

   - Service sending available alumni & available request -> other service (Could even handle within current service if you want :/)
   - Service to read back from queue
-> Let's say, we could abstract this with an interface, and then, could either handle internally, or handle wiwth queue from the inside (No one know right :))

   - API endpoint for Alums to get Matching stuff

1. Student sent request for request matching -> store this request in request DB table -> Need one API for this
2. Lambda need to get requests & alums to process -> need 1 schedule Service to send stuff into request Queue
3. Lambda process -> store in matching DB table -> need 1 service to read from the queue
4. Alums GET from matching table -> need 1 endpoint to give answer for Alums



## 10/8
### Current state
1. Done with UI for both /match and /profile
    - Complete merging the profile route
    - 2 steps Login with a new endpoint to fetch the UserPrincipal from the session -> current state or something in UI (I dont have a clear understand of why we need this while already having the session stored at Cookies)

2. Lovable doing pretty good at creating UI and following my logic.

However, there are these logic need to fix: - regarding profile creation
   - Return 404 NotFound might not be a good idea hen managing profile -> should return 200 and no profile I guess?
   - Force to create Profile at register - a bigger form  + 2 steps?
   - 
Current state of this issue is to gracefully handle 404 Error -> identify as not have -> and continue


3. Now, I will do the endpoint for Matching stuff



## 10/24
Two weeks return - And I forgot everything I had done. That's harsh. I have 2 hours to retrieve my memory & plan what goes next - including setting up a queue?
- I think I almost done/ or already done? - let's recheck again

Okay, current task is to make the queue, then try to handle it within the matching service.

Then, I need to write algo for processing. Currently, there are 2 ways
1. Send directly to chatGPT
2. Process manually - need more research on this


## 10/28
Here are works that I need to do & works that I have done:

1. Complete Setup RabbitMQ on Docker & test this.
2. Create mock data to send to RabbitMQ
3. Create fake data in Database - to test Algorithm
4. Re-check again all the queue logic
5. Current authentication using Error 404 -> Not true -> need to fix the loop during authorization

