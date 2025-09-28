import React from 'react';
import { TrendingUp, Calendar, Percent, Banknote } from 'lucide-react';

const PaymentSummary = ({ paymentData }) => {
  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }).format(amount);
  };

  const formatPercentage = (rate) => {
    return `${(rate * 100).toFixed(2)}%`;
  };

  const averageInterestRate = paymentData?.paymentEntries
    ? paymentData.paymentEntries.reduce((sum, entry) => sum + entry.interestRate, 0) / paymentData.paymentEntries.length
    : 0;

  return (
    <div>
      <h2 style={{ 
        marginBottom: '24px', 
        color: 'rgba(255, 255, 255, 0.95)', 
        fontSize: '1.5rem',
        fontWeight: '700',
        textAlign: 'left',
        textShadow: '0 2px 10px rgba(0, 0, 0, 0.3)'
      }}>
        Payment Summary
      </h2>
      
      {paymentData ? (
        <div className="summary">
          <div className="summary-item">
            <Banknote size={24} color="#667eea" style={{ marginBottom: '8px' }} />
            <h3>Original Principal</h3>
            <div className="value">{formatCurrency(paymentData.originalPrincipal)}</div>
          </div>
          
          <div className="summary-item">
            <TrendingUp size={24} color="#10b981" style={{ marginBottom: '8px' }} />
            <h3>Total Interest Paid</h3>
            <div className="value">{formatCurrency(paymentData.totalInterestPaid)}</div>
          </div>
          
          <div className="summary-item">
            <Banknote size={24} color="#f59e0b" style={{ marginBottom: '8px' }} />
            <h3>Total Amount Paid</h3>
            <div className="value">{formatCurrency(paymentData.totalAmountPaid)}</div>
          </div>
          
          <div className="summary-item">
            <Percent size={24} color="#8b5cf6" style={{ marginBottom: '8px' }} />
            <h3>Average Interest Rate</h3>
            <div className="value">{formatPercentage(averageInterestRate)}</div>
          </div>
          
          <div className="summary-item">
            <Calendar size={24} color="#ef4444" style={{ marginBottom: '8px' }} />
            <h3>Total Periods</h3>
            <div className="value">{paymentData.paymentEntries.length}</div>
          </div>
        </div>
      ) : (
        <div style={{ 
          textAlign: 'center', 
          padding: '40px 20px',
          color: 'rgba(255, 255, 255, 0.6)',
          fontStyle: 'italic'
        }}>
          Fill in the loan parameters and click "Calculate Payments" to see the payment summary.
        </div>
      )}
    </div>
  );
};

export default PaymentSummary;
