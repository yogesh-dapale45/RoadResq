package com.roadresq.servicerequest.util;

/** Distance maths for "is this request inside the provider's service radius?". */
public final class GeoUtils {

	private static final double EARTH_RADIUS_KM = 6371.0;

	private GeoUtils() {
	}

	/** Straight-line distance over the earth's surface in km (Haversine formula). */
	public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
		double dLat = Math.toRadians(lat2 - lat1);
		double dLng = Math.toRadians(lng2 - lng1);
		double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
				+ Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
				* Math.sin(dLng / 2) * Math.sin(dLng / 2);
		return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
	}

	/** A square around a point that fully contains the circle of the given radius. */
	public record BoundingBox(double minLat, double maxLat, double minLng, double maxLng) {
	}

	/**
	 * Used to let the database discard far-away requests cheaply;
	 * the exact distance check (distanceKm) is done afterwards.
	 */
	public static BoundingBox boundingBox(double lat, double lng, double radiusKm) {
		double latDelta = Math.toDegrees(radiusKm / EARTH_RADIUS_KM);
		double cosLat = Math.max(Math.cos(Math.toRadians(lat)), 0.01);   // avoid dividing by ~0 near the poles
		double lngDelta = Math.toDegrees(radiusKm / (EARTH_RADIUS_KM * cosLat));
		return new BoundingBox(lat - latDelta, lat + latDelta, lng - lngDelta, lng + lngDelta);
	}
}
