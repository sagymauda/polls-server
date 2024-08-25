<a id="readme-top"></a>

<h3 align="center">Survey</h3>

<details>
  <ol>
      <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
        <li><a href="#runcommands">RunCommands</a></li>
      </ul>
    </li>
 </ol>
</details>


### About The Project

surveys system in order to create  a survey ,answer asurvey and get a survey aswell who answerd th survey
<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Built With

java 21 with spring boot and reactive programming 
<p align="right">(<a href="#readme-top">back to top</a>)</p>


### Getting Started

follow the  instructions in order to set up your project locally. To get a local copy up and running follow these simple example steps.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Prerequisites

Docker desktop 

<p align="right">(<a href="#readme-top">back to top</a>)</p>


### Installation

1. Clone the repo
   ```sh
   git clone https://github.com/sagymauda/Survey.git
   ```
2. open cmd and navigate to the project locatin
3. create an image in docker
   ```sh
   docker build .
   ```
4. build the docker container
   ```sh
   docker compose build
   ```
5. start the docker container 
   ```sh
   docker compose build
   ```
6. in case you want to create the docker container only with redis use 
   ```sh
   docker compose up redis
   ```
 <p align="right">(<a href="#readme-top">back to top</a>)</p>


 ### RunCommands
 ```
 #get all polls(GET)
 http://localhost:8080/poll
(will show the user only the started polls meaning current time is after ActiveFrom)

 #create a pol(POST)
 http://localhost:8080/poll

 {
        "question": "im on the edge of glory? ",
        "answers": [
            {
                "answer": "yes",
                "counter": 0
            },
            {
                "answer": "no",
                "counter": 0
            },
            {
                "answer": "sure",
                "counter": 0
            },
            {
                "answer": "maybe",
                "counter": 0
            }
        ],
        "createdAt": 1724500129232,
         "activeFrom": 1724500129232,
         "activeTill": 1724507329232
        
    }

 #get poll by id(GET)
id for example :f6c5efac-1088-4899-bd4e-a3c4d72615c9
 http://localhost:8080/poll/f6c5efac-1088-4899-bd4e-a3c4d72615c9
(will show the user only the active poll)

 #answer survey
id for example : 9a8cf106-bce4-4d9b-897c-928639402a21
and then ?answerNumber= with answer number (0 , 1, 2 etc ...)
http://localhost:8080/poll/9a8cf106-bce4-4d9b-897c-928639402a21?answerNumber=0
(answerd poll needs to be active meaning current time is after ActiveFrom and before ActiveTill)

 ```
<p align="right">(<a href="#readme-top">back to top</a>)</p>


