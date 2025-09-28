import React, { useState, useEffect } from 'react';
import { Calculator } from 'lucide-react';
import PaymentForm from './components/PaymentForm';
import PaymentTable from './components/PaymentTable';
import PaymentSummary from './components/PaymentSummary';
import SavedCalculationsModal from './components/SavedCalculationsModal';
import { paymentService } from './services/api';
import { savedInputsService } from './services/savedInputsService';

function App() {
  const [paymentData, setPaymentData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [additionalPayments, setAdditionalPayments] = useState({});
  const [originalRequest, setOriginalRequest] = useState(null);
  
  // Saved inputs state
  const [savedInputs, setSavedInputs] = useState([]);
  const [showSavedInputs, setShowSavedInputs] = useState(false);

  // Load saved inputs on component mount
  useEffect(() => {
    loadSavedInputs();
  }, []);

  const loadSavedInputs = () => {
    const inputs = savedInputsService.getSavedInputs();
    setSavedInputs(inputs);
  };

  const handleLoadSavedInput = (inputId) => {
    const inputData = savedInputsService.loadInput(inputId);
    if (inputData) {
      // This will be handled by PaymentForm through a ref or callback
      setShowSavedInputs(false);
      // Trigger a custom event that PaymentForm can listen to
      window.dispatchEvent(new CustomEvent('loadSavedInput', { detail: inputData }));
    }
  };

  const handleDeleteSavedInput = (inputId) => {
    const success = savedInputsService.deleteInput(inputId);
    if (success) {
      loadSavedInputs();
    }
  };

  const handleCalculationSaved = () => {
    // Refresh the saved inputs list when a new calculation is saved
    loadSavedInputs();
  };

  const handleCalculate = async (request) => {
    setLoading(true);
    setError(null);
    try {
      const response = await paymentService.calculatePayments(request);
      setPaymentData(response);
      setOriginalRequest(request);
      setAdditionalPayments({});
    } catch (err) {
      setError(err.response?.data?.message || 'An error occurred while calculating payments');
    } finally {
      setLoading(false);
    }
  };

  const handleAdditionalPaymentChange = async (periodNumber, additionalPayment) => {
    console.log('Additional payment change:', { periodNumber, additionalPayment });
    const newAdditionalPayments = {
      ...additionalPayments,
      [periodNumber]: additionalPayment
    };
    setAdditionalPayments(newAdditionalPayments);

    if (paymentData && originalRequest) {
      setLoading(true);
      try {

        const additionalPaymentRequests = Object.entries(newAdditionalPayments)
          .filter(([period, amount]) => amount > 0)
          .map(([period, amount]) => ({
            periodNumber: parseInt(period),
            additionalPayment: amount
          }));

        console.log('Sending recalculation request:', { originalRequest, additionalPaymentRequests });
        const response = await paymentService.recalculateWithCustomPayments(
          originalRequest,
          additionalPaymentRequests
        );
        setPaymentData(response);
      } catch (err) {
        setError(err.response?.data?.message || 'An error occurred while recalculating payments');
      } finally {
        setLoading(false);
      }
    }
  };


  return (
    <div className="container">
      <header className="fade-in" style={{ 
        textAlign: 'left', 
        marginBottom: '24px',
        padding: '16px 0'
      }}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '12px',
          marginBottom: '8px'
        }}>
          <div style={{
            background: 'rgba(255, 255, 255, 0.1)',
            backdropFilter: 'blur(20px)',
            borderRadius: '12px',
            padding: '8px',
            border: '1px solid rgba(255, 255, 255, 0.2)',
            boxShadow: '0 4px 16px rgba(31, 38, 135, 0.37)'
          }}>
            <Calculator size={24} color="rgba(255, 255, 255, 0.9)" aria-hidden="true" />
          </div>
          <h1 style={{ 
            color: 'rgba(255, 255, 255, 0.95)', 
            fontSize: '1.5rem', 
            fontWeight: '700',
            margin: 0,
            textShadow: '0 2px 10px rgba(0, 0, 0, 0.3)',
            letterSpacing: '-0.01em'
          }}>
            Credit Payment Calculator
          </h1>
        </div>
        <p style={{ 
          color: 'rgba(255, 255, 255, 0.7)', 
          fontSize: '0.9rem',
          fontWeight: '400',
          margin: 0,
          lineHeight: '1.4'
        }}>
          Calculate loan payments with multiple interest rates and custom payment options
        </p>
      </header>

      <section className="glass-card slide-up" aria-labelledby="payment-summary" style={{ 
        animationDelay: '0.1s',
        marginBottom: '24px'
      }}>
        <PaymentSummary paymentData={paymentData} />
      </section>

      <main className="main-layout">
        <div className="left-column">
          <section className="glass-card slide-up" aria-labelledby="loan-parameters">
            <PaymentForm 
              onCalculate={handleCalculate} 
              loading={loading}
              showSavedInputs={showSavedInputs}
              setShowSavedInputs={setShowSavedInputs}
              onCalculationSaved={handleCalculationSaved}
            />
            {error && (
              <div className="error fade-in" role="alert" aria-live="polite">
                {error}
              </div>
            )}
          </section>
        </div>

        <div className="right-column">
          <PaymentTable 
            paymentData={paymentData}
            additionalPayments={additionalPayments}
            onAdditionalPaymentChange={handleAdditionalPaymentChange}
          />
        </div>
      </main>

      {/* Saved Inputs Modal */}
      <SavedCalculationsModal
        isOpen={showSavedInputs}
        onClose={() => setShowSavedInputs(false)}
        savedInputs={savedInputs}
        onLoadInput={handleLoadSavedInput}
        onDeleteInput={handleDeleteSavedInput}
      />
    </div>
  );
}

export default App;
