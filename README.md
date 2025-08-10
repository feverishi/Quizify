# Q&A Quiz Application

A simple Spring Boot and React application that generates trivia questions using AI and provides an interactive quiz experience.

## Architecture Overview

This application follows an efficient architecture where:
- The frontend makes a single API call to get a complete batch of questions
- The backend generates this batch using one AI call to OpenAI
- Subsequent "Next Question" clicks are handled entirely within the React frontend
- No additional API calls are needed during the quiz session

## Prerequisites

- Java 17 or higher
- Node.js 16 or higher
- Gemini API key (from Google AI Studio)
- Maven (for backend)
- npm (for frontend)

## Setup Instructions

### 1. Clone and Setup

```bash
git clone <your-repo-url>
cd Quizify
```

### 2. Quick Start

1. **Create a `.env` file in the root directory:**
   ```bash
   # Create .env file with your Gemini API key
   echo API_KEY=your_gemini_api_key_here > .env
   ```
   
   **Get your API key from:** [Google AI Studio](https://makersuite.google.com/app/apikey)

2. **Run the setup and start:**
   ```bash
   # This will install dependencies and guide you through API key setup
   setup.bat
   
   # Then start the application
   start.bat
   ```

The application will start both servers automatically:
- Backend: `http://localhost:8080`
- Frontend: `http://localhost:3000`

### 3. Manual Setup (Alternative)

If you prefer to set up manually:

1. **Install backend dependencies:**
   ```bash
   cd backend
   mvnw.cmd clean compile
   ```

2. **Install frontend dependencies:**
   ```bash
   cd frontend
   npm install
   ```

3. **Create `.env` file with your API key:**
   ```
   API_KEY=your_actual_gemini_api_key_here
   ```

4. **Start the application:**
   ```bash
   start.bat
   ```

## How It Works

1. **Initial Load**: The React app makes a single API call to `/api/quiz/start?topic=YourTopic`
2. **AI Generation**: The backend uses Google's Gemini AI to generate 10 trivia questions on the specified topic
3. **Client-Side Navigation**: All question navigation happens in the React frontend
4. **Stateless Backend**: The backend doesn't maintain any session state

## API Endpoints

- `GET /api/quiz/start` - Generates and returns a new batch of 10 trivia questions

## Project Structure

```
Quizify/
├── backend/
│   ├── src/main/java/com/example/qaapp/
│   │   ├── controller/QuizController.java
│   │   ├── service/AiQuestionService.java
│   │   ├── model/Question.java
│   │   ├── model/QuestionList.java
│   │   └── QaAppApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
└── frontend/
    ├── src/
    │   ├── App.js
    │   ├── App.css
    │   ├── index.js
    │   └── index.css
    ├── public/
    │   └── index.html
    └── package.json
```

## Features

- ✅ AI-generated trivia questions
- ✅ Clean, responsive UI
- ✅ Progress tracking
- ✅ Reveal/hide answers
- ✅ Quiz completion with restart option
- ✅ Error handling and loading states
- ✅ CORS configured for development

## Technologies Used

**Backend:**
- Spring Boot 3.2.0
- Google Gemini AI integration
- Java 17
- Maven

**Frontend:**
- React 18
- Modern CSS with gradients and animations
- Fetch API for HTTP requests

## Customization

You can easily customize the quiz by modifying the `QuizController.java`:
- Change the topic from "General Knowledge" to any subject
- Adjust the number of questions (currently set to 10)
- Modify the AI prompt in `AiQuestionService.java` for different question styles

## Troubleshooting

1. **Backend won't start**: Check that you have Java 17+ and your `.env` file contains a valid Gemini API key
2. **"API_KEY not found" error**: Make sure your `.env` file exists in the root directory with `API_KEY=your_key`
3. **Frontend can't connect**: Ensure the backend is running on port 8080
4. **CORS errors**: The proxy in package.json should handle this automatically
5. **API key errors**: Verify your Gemini API key is valid and has sufficient credits
6. **Sample questions only**: Check the console logs for API errors and ensure your API key has proper permissions

### .env File Setup:
Create a `.env` file in the root directory:
```
API_KEY=your_actual_gemini_api_key_here
```

**Note:** The `.env` file should be in the same directory as `start.bat` and `setup.bat`

## License

This project is open source and available under the MIT License.
