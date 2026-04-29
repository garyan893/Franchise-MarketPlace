package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.ApplicationDTO;
import com.Franchise.Franchise.entity.Application;
import com.Franchise.Franchise.entity.ApplicationStatus;
import com.Franchise.Franchise.entity.Franchise;
import com.Franchise.Franchise.entity.NotificationType;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.exception.DuplicateApplicationException;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.ApplicationRepository;
import com.Franchise.Franchise.repository.FranchiseRepository;
import com.Franchise.Franchise.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private FranchiseRepository franchiseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public ApplicationDTO applyForFranchise(Long franchiseId, ApplicationDTO applicationDTO, String applicantEmail) {
        log.info("User {} applying for franchise {}", applicantEmail, franchiseId);

        // Check if user already applied for this franchise
        User applicant = userRepository.findByEmail(applicantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Optional<Application> existingApplication = applicationRepository.findByApplicantIdAndFranchiseId(
                applicant.getId(), franchiseId
        );

        if (existingApplication.isPresent()) {
            throw new DuplicateApplicationException("You have already applied for this franchise");
        }

        Franchise franchise = franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        Application application = Application.builder()
                .franchise(franchise)
                .applicant(applicant)
                .status(ApplicationStatus.APPLIED)
                .message(applicationDTO.getMessage())
                .proposedInvestment(applicationDTO.getProposedInvestment())
                .build();

        Application savedApplication = applicationRepository.save(application);

        // Update franchise total applications count
        franchise.setTotalApplications(franchise.getTotalApplications() + 1);
        franchiseRepository.save(franchise);

        log.info("Application submitted: {}", savedApplication.getId());
        notificationService.createNotification(
                franchise.getVendor(),
                applicant.getName() + " applied for " + franchise.getTitle(),
                NotificationType.APPLICATION
        );
        runAfterCommit(() -> emailService.sendNewApplicationEmail(savedApplication));

        return convertToDTO(savedApplication);
    }

    public ApplicationDTO getApplicationById(Long applicationId) {
        log.info("Fetching application: {}", applicationId);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        return convertToDTO(application);
    }

    public Page<ApplicationDTO> getApplicationsByApplicant(String applicantEmail, Pageable pageable) {
        log.info("Fetching applications for user: {}", applicantEmail);

        User applicant = userRepository.findByEmail(applicantEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<Application> applicationPage = applicationRepository.findByApplicantId(applicant.getId(), pageable);
        return applicationPage.map(this::convertToDTO);
    }

    public Page<ApplicationDTO> getApplicationsByVendor(String vendorEmail, Pageable pageable) {
        log.info("Fetching applications for vendor: {}", vendorEmail);

        User vendor = userRepository.findByEmail(vendorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        Page<Application> applicationPage = applicationRepository.findByVendorId(vendor.getId(), pageable);
        return applicationPage.map(this::convertToDTO);
    }

    public Page<ApplicationDTO> getApplicationsByFranchise(Long franchiseId, Pageable pageable) {
        log.info("Fetching applications for franchise: {}", franchiseId);

        franchiseRepository.findById(franchiseId)
                .orElseThrow(() -> new ResourceNotFoundException("Franchise not found"));

        Page<Application> applicationPage = applicationRepository.findByFranchiseId(franchiseId, pageable);
        return applicationPage.map(this::convertToDTO);
    }

    @Transactional
    public ApplicationDTO approveApplication(Long applicationId, String vendorEmail) {
        return updateApplicationStatus(applicationId, ApplicationStatus.APPROVED, null, vendorEmail);
    }

    @Transactional
    public ApplicationDTO rejectApplication(Long applicationId, String vendorComment, String vendorEmail) {
        return updateApplicationStatus(applicationId, ApplicationStatus.REJECTED, vendorComment, vendorEmail);
    }

    @Transactional
    public ApplicationDTO updateApplicationStatus(Long applicationId, ApplicationStatus status, String vendorComment, String vendorEmail) {
        log.info("Updating application {} to status {}", applicationId, status);
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        // Verify vendor authorization
        if (!application.getFranchise().getVendor().getEmail().equals(vendorEmail)) {
            throw new ResourceNotFoundException("You are not authorized to modify this application");
        }

        application.setStatus(status);
        if (vendorComment != null) {
            application.setVendorComment(vendorComment);
        }
        if (status == ApplicationStatus.APPROVED) {
            application.setApprovedAt(LocalDateTime.now());
            application.setRejectedAt(null);
        } else if (status == ApplicationStatus.REJECTED) {
            application.setRejectedAt(LocalDateTime.now());
            application.setApprovedAt(null);
        }

        Application updatedApplication = applicationRepository.save(application);
        notificationService.createNotification(
                application.getApplicant(),
                "Your application for " + application.getFranchise().getTitle() + " is now " + status.name().replace('_', ' '),
                NotificationType.STATUS_UPDATE
        );
        prepareEmailData(updatedApplication);
        if (status == ApplicationStatus.APPROVED || status == ApplicationStatus.REJECTED) {
            runAfterCommit(() -> emailService.sendApplicationStatusEmail(updatedApplication));
        }

        return convertToDTO(updatedApplication);
    }

    private ApplicationDTO convertToDTO(Application application) {
        return modelMapper.map(application, ApplicationDTO.class);
    }

    private void runAfterCommit(Runnable action) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            action.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }

    private void prepareEmailData(Application application) {
        application.getApplicant().getEmail();
        application.getApplicant().getName();
        application.getFranchise().getTitle();
        application.getFranchise().getVendor().getName();
        application.getFranchise().getVendor().getEmail();
    }
}
