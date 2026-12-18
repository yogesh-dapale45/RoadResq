package com.roadresq.servicerequest.repository;

import com.roadresq.servicerequest.entity.RequestStatus;
import com.roadresq.servicerequest.entity.ServiceRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

	// ---------- loading (details are fetched together with the request) ----------

	@Override
	@EntityGraph(attributePaths = "details")
	Optional<ServiceRequest> findById(Long id);

	// ---------- customer side ----------

	/** Always filtered by customerId so a customer can never reach someone else's request. */
	@EntityGraph(attributePaths = "details")
	Optional<ServiceRequest> findByIdAndCustomerId(Long id, Long customerId);

	@EntityGraph(attributePaths = "details")
	List<ServiceRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

	@EntityGraph(attributePaths = "details")
	List<ServiceRequest> findByCustomerIdAndStatusOrderByCreatedAtDesc(Long customerId, RequestStatus status);

	/** Only needs the lean table, so details are not loaded. */
	boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<RequestStatus> statuses);

	// ---------- provider side ----------

	@EntityGraph(attributePaths = "details")
	List<ServiceRequest> findByProviderIdOrderByCreatedAtDesc(Long providerId);

	@EntityGraph(attributePaths = "details")
	List<ServiceRequest> findByProviderIdAndStatusOrderByCreatedAtDesc(Long providerId, RequestStatus status);

	boolean existsByProviderIdAndStatusIn(Long providerId, Collection<RequestStatus> statuses);

	/**
	 * Open requests for the given services inside a square area. The service then keeps only
	 * those within the provider's exact radius. Oldest first, so waiting customers come first.
	 */
	@EntityGraph(attributePaths = "details")
	@Query("select r from ServiceRequest r "
			+ "where r.status = :status and r.serviceTypeId in :serviceTypeIds "
			+ "and r.latitude between :minLat and :maxLat "
			+ "and r.longitude between :minLng and :maxLng "
			+ "order by r.createdAt asc")
	List<ServiceRequest> findOpenRequestsInArea(@Param("status") RequestStatus status,
												@Param("serviceTypeIds") Collection<Long> serviceTypeIds,
												@Param("minLat") double minLat,
												@Param("maxLat") double maxLat,
												@Param("minLng") double minLng,
												@Param("maxLng") double maxLng);

	// ---------- the "first provider wins" update ----------

	/**
	 * Assigns the request ONLY IF it is still SEARCHING. The check and the change happen in one
	 * database statement, so when two providers accept at the same moment exactly one of them
	 * gets 1 back and the other gets 0.
	 */
	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update ServiceRequest r set r.providerId = :providerId, r.status = :assigned, "
			+ "r.providerDistanceKm = :distanceKm, "
			+ "r.assignedAt = :now, r.updatedAt = :now, r.version = r.version + 1 "
			+ "where r.id = :id and r.status = :searching")
	int assignIfSearching(@Param("id") Long id,
						  @Param("providerId") Long providerId,
						  @Param("assigned") RequestStatus assigned,
						  @Param("searching") RequestStatus searching,
						  @Param("distanceKm") Double distanceKm,
						  @Param("now") LocalDateTime now);

	/** Moves the assigned provider's own request from one status to the next, only if it is still in the expected status. */
	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update ServiceRequest r set r.status = :next, r.updatedAt = :now, r.version = r.version + 1 "
			+ "where r.id = :id and r.providerId = :providerId and r.status = :expected")
	int moveStatus(@Param("id") Long id,
				   @Param("providerId") Long providerId,
				   @Param("expected") RequestStatus expected,
				   @Param("next") RequestStatus next,
				   @Param("now") LocalDateTime now);

	/** IN_PROGRESS -> COMPLETED, only for the assigned provider and only if the work was really in progress. */
	@Transactional
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("update ServiceRequest r set r.status = :completed, r.completedAt = :now, r.updatedAt = :now, "
			+ "r.version = r.version + 1 "
			+ "where r.id = :id and r.providerId = :providerId and r.status = :inProgress")
	int completeIfInProgress(@Param("id") Long id,
							 @Param("providerId") Long providerId,
							 @Param("inProgress") RequestStatus inProgress,
							 @Param("completed") RequestStatus completed,
							 @Param("now") LocalDateTime now);

	// ---------- used by provider-service ("who is free?") ----------

	/** Which of the given providers currently have a job (assigned, on the way or in progress). */
	@Query("select distinct r.providerId from ServiceRequest r "
			+ "where r.providerId in :providerIds and r.status in :statuses")
	List<Long> findBusyProviderIds(@Param("providerIds") Collection<Long> providerIds,
								   @Param("statuses") Collection<RequestStatus> statuses);
}
