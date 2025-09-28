import React, { useState, useEffect, useRef } from 'react';
import { Plus, History, X, Play } from 'lucide-react';
import { savedInputsService } from '../services/savedInputsService';

const PaymentForm = ({ onCalculate, loading, showSavedInputs, setShowSavedInputs, onCalculationSaved }) => {
  const [principalAmount, setPrincipalAmount] = useState('');
  const [startDate, setStartDate] = useState(new Date().toISOString().split('T')[0]); // Default to today
  const [paymentMethod, setPaymentMethod] = useState('EQUAL_PRINCIPAL_PAY');
  const [interestRatePeriods, setInterestRatePeriods] = useState([
    { periodNumber: 1, interestRate: '', durationMonths: '', interestOnly: false }
  ]);
  
  const hasAutoLoaded = useRef(false);

  // Listen for load saved input events
  useEffect(() => {
    const handleLoadSavedInput = (event) => {
      const inputData = event.detail;
      setPrincipalAmount(inputData.principalAmount || '');
      setStartDate(inputData.startDate || new Date().toISOString().split('T')[0]);
      setPaymentMethod(inputData.paymentMethod || 'EQUAL_PRINCIPAL_PAY');
      setInterestRatePeriods(inputData.interestRatePeriods || [
        { periodNumber: 1, interestRate: '', durationMonths: '', interestOnly: false }
      ]);
    };

    window.addEventListener('loadSavedInput', handleLoadSavedInput);
    return () => window.removeEventListener('loadSavedInput', handleLoadSavedInput);
  }, []);

  // Auto-load latest calculation on component mount (only once)
  useEffect(() => {
    if (!hasAutoLoaded.current) {
      const latestInput = savedInputsService.getLatestInput();
      if (latestInput && latestInput.data) {
        const inputData = latestInput.data;
        
        setPrincipalAmount(inputData.principalAmount || '');
        setStartDate(inputData.startDate || new Date().toISOString().split('T')[0]);
        setPaymentMethod(inputData.paymentMethod || 'EQUAL_PRINCIPAL_PAY');
        setInterestRatePeriods(inputData.interestRatePeriods || [
          { periodNumber: 1, interestRate: '', durationMonths: '', interestOnly: false }
        ]);
        
        hasAutoLoaded.current = true;
        console.log('Auto-loaded latest calculation:', latestInput.name);
      }
    }
  }, []); // Empty dependency array - only run on mount


  const addInterestRatePeriod = () => {
    const lastPeriod = interestRatePeriods[interestRatePeriods.length - 1];
    const nextPeriodNumber = lastPeriod ? lastPeriod.periodNumber + 1 : 1;
    setInterestRatePeriods([
      ...interestRatePeriods,
      { periodNumber: nextPeriodNumber, interestRate: '', durationMonths: '', interestOnly: false }
    ]);
  };

  const removeInterestRatePeriod = (index) => {
    if (interestRatePeriods.length > 1) {
      setInterestRatePeriods(interestRatePeriods.filter((_, i) => i !== index));
    }
  };

  const updateInterestRatePeriod = (index, field, value) => {
    const updated = [...interestRatePeriods];
    updated[index] = { ...updated[index], [field]: value };
    setInterestRatePeriods(updated);
  };

  const triggerCalculation = () => {
    const request = {
      principalAmount: parseFloat(principalAmount),
      startDate: startDate,
      paymentMethod: paymentMethod,
      interestRatePeriods: interestRatePeriods
        .filter(period => period.interestRate && period.durationMonths)
        .map(period => ({
          periodNumber: parseInt(period.periodNumber),
          interestRate: parseFloat(period.interestRate) / 100, // Convert percentage to decimal
          durationMonths: parseInt(period.durationMonths),
          interestOnly: period.interestOnly
        }))
    };

    // Auto-save the input configuration before calculation
    const inputData = {
      principalAmount,
      startDate,
      paymentMethod,
      interestRatePeriods
    };
    
    const success = savedInputsService.saveInput(inputData);
    if (success) {
      console.log('Auto-saved calculation parameters');
      // Notify parent component to refresh saved inputs list
      if (onCalculationSaved) {
        onCalculationSaved();
      }
    }
    
    onCalculate(request);
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    triggerCalculation();
  };

  return (
    <form onSubmit={handleSubmit} role="form" aria-labelledby="loan-parameters">
      <div style={{ 
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        marginBottom: '32px',
        position: 'relative'
      }}>
        <h2 id="loan-parameters" style={{ 
          margin: 0,
          color: 'rgba(255, 255, 255, 0.95)', 
          fontSize: '2rem',
          fontWeight: '700',
          textShadow: '0 2px 10px rgba(0, 0, 0, 0.3)'
        }}>
          Loan Parameters
        </h2>
        
        <div style={{ 
          display: 'flex',
          gap: '12px',
          alignItems: 'center'
        }}>
          <button
            type="button"
            onClick={() => setShowSavedInputs(!showSavedInputs)}
            className="btn"
            aria-label="View saved calculations"
            title="Saved Calculations"
            style={{ 
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              background: 'rgba(255, 255, 255, 0.1)',
              border: '1px solid rgba(255, 255, 255, 0.2)',
              borderRadius: '12px',
              padding: '12px',
              minWidth: '48px',
              height: '48px'
            }}
          >
            <History size={20} aria-hidden="true" />
          </button>
          
          <button
            type="button"
            onClick={triggerCalculation}
            className="btn"
            aria-label="Calculate payments"
            title="Calculate Payments"
            disabled={loading}
            style={{ 
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              background: loading ? 'rgba(255, 255, 255, 0.05)' : 'rgba(255, 255, 255, 0.1)',
              border: loading ? '1px solid rgba(255, 255, 255, 0.1)' : '1px solid rgba(255, 255, 255, 0.2)',
              borderRadius: '12px',
              padding: '12px',
              minWidth: '48px',
              height: '48px',
              cursor: loading ? 'not-allowed' : 'pointer',
              opacity: loading ? 0.6 : 1
            }}
          >
            <Play size={20} aria-hidden="true" />
          </button>
        </div>
      </div>
      
      <div style={{ display: 'flex', flexDirection: 'column', gap: '20px', marginBottom: '24px' }}>
        <div className="form-group">
          <label htmlFor="principalAmount">Principal Amount ($)</label>
          <input
            type="number"
            id="principalAmount"
            value={principalAmount}
            onChange={(e) => setPrincipalAmount(e.target.value)}
            placeholder="e.g., 100000"
            step="0.01"
            min="0.01"
            required
            aria-describedby="principalAmount-help"
          />
          <div id="principalAmount-help" className="sr-only">
            Enter the total loan amount in dollars
          </div>
        </div>
        
        
        <div className="form-group">
          <label htmlFor="startDate">Start Date</label>
          <input
            type="date"
            id="startDate"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            required
            aria-describedby="startDate-help"
          />
          <div id="startDate-help" className="sr-only">
            Select the date when the loan payments will begin
          </div>
        </div>
      </div>

      <div className="form-group">
        <label>Payment Method</label>
        <div className="toggle-container">
          <div 
            className={`toggle-switch ${paymentMethod === 'ANNUITY' ? 'active' : ''}`}
            onClick={() => setPaymentMethod(paymentMethod === 'EQUAL_PRINCIPAL_PAY' ? 'ANNUITY' : 'EQUAL_PRINCIPAL_PAY')}
            role="button"
            tabIndex={0}
            onKeyPress={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                setPaymentMethod(paymentMethod === 'EQUAL_PRINCIPAL_PAY' ? 'ANNUITY' : 'EQUAL_PRINCIPAL_PAY');
              }
            }}
            aria-label={`Payment method: ${paymentMethod === 'EQUAL_PRINCIPAL_PAY' ? 'Simple Amortization' : 'Annuity'}`}
          />
          <div className="toggle-labels">
            <div className={`toggle-label ${paymentMethod === 'EQUAL_PRINCIPAL_PAY' ? 'selected' : ''}`}>
              Simple Amortization
            </div>
            <div className={`toggle-label ${paymentMethod === 'ANNUITY' ? 'selected' : ''}`}>
              Annuity (Equal Payments)
            </div>
          </div>
        </div>
        <p style={{ 
          marginTop: '12px', 
          color: 'rgba(255, 255, 255, 0.7)', 
          fontSize: '14px',
          fontStyle: 'italic'
        }}>
          {paymentMethod === 'EQUAL_PRINCIPAL_PAY' 
            ? 'Principal payments are distributed evenly over remaining periods'
            : 'Equal monthly payments with varying principal/interest ratios'
          }
        </p>
      </div>

      <fieldset className="glass-fieldset">
        <legend className="glass-legend">
          Interest Rate Periods
        </legend>
        <p>
          Define different interest rates for different periods. For example: 5.5% for the first 12 months, then 6.0% for the next 24 months.
        </p>
        
        {interestRatePeriods.map((period, index) => (
          <div key={index} className="interest-rate-period" role="group" aria-labelledby={`period-${index}-legend`}>
            <div id={`period-${index}-legend`} className="sr-only">
              Interest rate period {index + 1}
            </div>
            
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
              <h4 style={{ 
                margin: 0, 
                color: 'rgba(255, 255, 255, 0.9)', 
                fontSize: '16px',
                fontWeight: '600'
              }}>
                Period {index + 1}
              </h4>
              {interestRatePeriods.length > 1 && (
                <button
                  type="button"
                  onClick={() => removeInterestRatePeriod(index)}
                  className="remove-btn"
                  aria-label={`Remove interest rate period ${index + 1}`}
                  title="Remove this interest rate period"
                  style={{ padding: '6px' }}
                >
                  <X size={14} aria-hidden="true" />
                </button>
              )}
            </div>
            
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px', marginBottom: '12px' }}>
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label htmlFor={`periodNumber-${index}`}>Start Period</label>
                <input
                  type="number"
                  id={`periodNumber-${index}`}
                  value={period.periodNumber}
                  onChange={(e) => updateInterestRatePeriod(index, 'periodNumber', e.target.value)}
                  min="1"
                  required
                  title="The payment period when this interest rate starts"
                  aria-describedby={`periodNumber-${index}-help`}
                />
                <div id={`periodNumber-${index}-help`} className="sr-only">
                  The payment period when this interest rate starts
                </div>
              </div>
              
              <div className="form-group" style={{ marginBottom: 0 }}>
                <label htmlFor={`durationMonths-${index}`}>Duration (months)</label>
                <input
                  type="number"
                  id={`durationMonths-${index}`}
                  value={period.durationMonths}
                  onChange={(e) => updateInterestRatePeriod(index, 'durationMonths', e.target.value)}
                  placeholder="e.g., 12"
                  min="1"
                  required
                  title="How many months this interest rate applies for"
                  aria-describedby={`durationMonths-${index}-help`}
                />
                <div id={`durationMonths-${index}-help`} className="sr-only">
                  How many months this interest rate applies for
                </div>
              </div>
            </div>
            
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div className="form-group" style={{ marginBottom: 0, flex: 1, marginRight: '12px' }}>
                <label htmlFor={`interestRate-${index}`}>Interest Rate (%)</label>
                <input
                  type="number"
                  id={`interestRate-${index}`}
                  value={period.interestRate}
                  onChange={(e) => updateInterestRatePeriod(index, 'interestRate', e.target.value)}
                  placeholder="e.g., 5.5"
                  step="0.01"
                  min="0"
                  required
                  aria-describedby={`interestRate-${index}-help`}
                />
                <div id={`interestRate-${index}-help`} className="sr-only">
                  Annual interest rate as a percentage
                </div>
              </div>
              
              <div className="checkbox-container" style={{ flex: '0 0 auto', marginTop: '20px' }}>
                <input
                  type="checkbox"
                  id={`interestOnly-${index}`}
                  checked={period.interestOnly}
                  onChange={(e) => updateInterestRatePeriod(index, 'interestOnly', e.target.checked)}
                  title="Check if this period should be interest-only (no principal payment)"
                  aria-describedby={`interestOnly-${index}-help`}
                />
                <label htmlFor={`interestOnly-${index}`}>
                  Interest Only
                </label>
                <div id={`interestOnly-${index}-help`} className="sr-only">
                  Check if this period should be interest-only with no principal payment
                </div>
              </div>
            </div>
          </div>
        ))}
        
        <button
          type="button"
          onClick={addInterestRatePeriod}
          className="add-btn"
          aria-label="Add new interest rate period"
        >
          <Plus size={16} style={{ marginRight: '8px' }} aria-hidden="true" />
          Add Interest Rate Period
        </button>
      </fieldset>


      <button
        type="submit"
        className="btn"
        disabled={loading}
        style={{ marginTop: '12px', width: '100%' }}
        aria-describedby="submit-help"
      >
        {loading ? 'Calculating...' : 'Calculate Payments'}
      </button>
      <div id="submit-help" className="sr-only">
        Calculate loan payments based on the parameters above
      </div>

    </form>
  );
};

export default PaymentForm;
