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
 #get all surveys 
 http://localhost:8080/survey/Surveys

 #create a survey
 http://localhost:8080/survey/create

 {
        "id": "love",
        "question": "do you love me ",
        "answers": [
            "yes",
            "no",
            "sure",
            "maybe"
            ],
        "peopleAnswers": {
            "1": 0,
            "2": 0,
            "3": 0,
            "4": 0
        }
    }

 #get survey by id
 http://localhost:8080/survey/get?id=id of the survey

 #answer survey
 http://localhost:8080/survey/answer?id=id of the survey &answerNumber= answer number (1 ,2, 3, 4)

 #show survey results 
 http://localhost:8080/survey/show_survey_results?id=id of the survey

 ```
<p align="right">(<a href="#readme-top">back to top</a>)</p>


