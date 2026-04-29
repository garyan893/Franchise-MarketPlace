import React from 'react';

const FINAL_STATUSES = ['APPROVED', 'REJECTED'];

const StatusTimeline = ({ status }) => {
  const normalizedStatus = status === 'PENDING' ? 'APPLIED' : status;
  const steps = ['APPLIED', 'UNDER_REVIEW', FINAL_STATUSES.includes(normalizedStatus) ? normalizedStatus : 'APPROVED'];
  const activeIndex = steps.indexOf(normalizedStatus);

  return (
    <div className="status-timeline">
      {steps.map((step, index) => (
        <div key={`${step}-${index}`} className={`timeline-step ${index <= activeIndex ? 'active' : ''} ${step === 'REJECTED' ? 'rejected' : ''}`}>
          <span />
          <small>{step.replace('_', ' ')}</small>
        </div>
      ))}
    </div>
  );
};

export default StatusTimeline;
