import React, { useState, useEffect } from 'react';
import './App.css';

function App() {
  // State variables
  const [quiz, setQuiz] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isAnswerVisible, setIsAnswerVisible] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState(null);
  const [topic, setTopic] = useState('');
  const [hasStarted, setHasStarted] = useState(false);

  // Function to fetch quiz data from backend
  const fetchQuiz = async (selectedTopic) => {
    setIsLoading(true);
    setError(null);
    
    try {
      const topicParam = selectedTopic || 'General Knowledge';
      const response = await fetch(`/api/quiz/start?topic=${encodeURIComponent(topicParam)}`);
      
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      const data = await response.json();
      setQuiz(data.questions);
      setCurrentIndex(0);
      setIsAnswerVisible(false);
      setHasStarted(true);
    } catch (err) {
      setError('Failed to load quiz questions. Please try again.');
      console.error('Error fetching quiz:', err);
    } finally {
      setIsLoading(false);
    }
  };

  // Function to handle starting quiz with topic
  const handleStartQuiz = (e) => {
    e.preventDefault();
    if (topic.trim() === '') {
      setError('Please enter a topic for your quiz.');
      return;
    }
    fetchQuiz(topic);
  };

  // Function to handle moving to next question
  const handleNextQuestion = () => {
    setIsAnswerVisible(false);
    setCurrentIndex(prevIndex => prevIndex + 1);
  };

  // Function to start over
  const handleStartOver = () => {
    setHasStarted(false);
    setTopic('');
    setQuiz([]);
    setCurrentIndex(0);
    setIsAnswerVisible(false);
    setError(null);
  };

  // Function to reveal answer
  const handleRevealAnswer = () => {
    setIsAnswerVisible(true);
  };

  // Render loading state
  if (isLoading) {
    return (
      <div className="app">
        <div className="loading">
          <h2>Loading your quiz...</h2>
          <p>Generating questions about "{topic}" with AI, please wait...</p>
        </div>
      </div>
    );
  }

  // Render topic selection form
  if (!hasStarted) {
    return (
      <div className="app">
        <div className="topic-selection">
          <h1>🧠 AI Quiz Generator</h1>
          <p>Enter any topic and get 10 AI-generated trivia questions!</p>
          
          <form onSubmit={handleStartQuiz} className="topic-form">
            <div className="input-group">
              <input
                type="text"
                value={topic}
                onChange={(e) => setTopic(e.target.value)}
                placeholder="Enter a topic (e.g., Science, History, Movies, Sports...)"
                className="topic-input"
                maxLength={100}
              />
              <button type="submit" className="start-button">
                Start Quiz
              </button>
            </div>
          </form>

          {error && (
            <div className="error-message">
              <p>{error}</p>
            </div>
          )}

          <div className="example-topics">
            <p>Popular topics:</p>
            <div className="topic-buttons">
              {['Science', 'History', 'Movies', 'Sports', 'Geography', 'Literature'].map((exampleTopic) => (
                <button
                  key={exampleTopic}
                  onClick={() => setTopic(exampleTopic)}
                  className="example-topic-button"
                >
                  {exampleTopic}
                </button>
              ))}
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Render error state
  if (error) {
    return (
      <div className="app">
        <div className="error">
          <h2>Oops! Something went wrong</h2>
          <p>{error}</p>
          <button onClick={() => setError(null)} className="retry-button">
            Try Again
          </button>
        </div>
      </div>
    );
  }

  // Render completion state
  if (quiz.length > 0 && currentIndex >= quiz.length) {
    return (
      <div className="app">
        <div className="completion">
          <h2>🎉 Congratulations!</h2>
          <p>You've completed the quiz on "{topic}"!</p>
          <p>You answered all {quiz.length} questions.</p>
          <div className="completion-buttons">
            <button onClick={handleStartOver} className="start-over-button">
              Try New Topic
            </button>
            <button onClick={() => fetchQuiz(topic)} className="retry-topic-button">
              Retry "{topic}"
            </button>
          </div>
        </div>
      </div>
    );
  }

  // Render quiz state
  if (quiz.length > 0) {
    const currentQuestion = quiz[currentIndex];
    
    return (
      <div className="app">
        <div className="quiz-container">
          <div className="quiz-header">
            <h1>Quiz: {topic}</h1>
            <div className="progress">
              Question {currentIndex + 1} of {quiz.length}
            </div>
            <button onClick={handleStartOver} className="change-topic-button">
              Change Topic
            </button>
          </div>
          
          <div className="question-card">
            <div className="question">
              <h2>{currentQuestion.text}</h2>
            </div>
            
            {isAnswerVisible && (
              <div className="answer">
                <h3>Answer:</h3>
                <p>{currentQuestion.answer}</p>
              </div>
            )}
            
            <div className="button-container">
              {!isAnswerVisible ? (
                <button 
                  onClick={handleRevealAnswer}
                  className="reveal-button"
                >
                  Reveal Answer
                </button>
              ) : (
                <button 
                  onClick={handleNextQuestion}
                  className="next-button"
                >
                  {currentIndex + 1 === quiz.length ? 'Finish Quiz' : 'Next Question'}
                </button>
              )}
            </div>
          </div>
        </div>
      </div>
    );
  }

  // Fallback render
  return (
    <div className="app">
      <div className="loading">
        <h2>Preparing your quiz...</h2>
      </div>
    </div>
  );
}

export default App;
