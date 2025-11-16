package in.ns.main.service;

import in.ns.main.dto.LocationRequest;
import in.ns.main.dto.LocationResponse;

public interface LocationService {
	LocationResponse updateUserLocation(LocationRequest request,
			String username);
}
