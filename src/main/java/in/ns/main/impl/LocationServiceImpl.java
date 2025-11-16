package in.ns.main.impl;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import in.ns.main.dto.LocationRequest;
import in.ns.main.dto.LocationResponse;
import in.ns.main.repository.UserRepository;
import in.ns.main.service.LocationService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {

	private final UserRepository userRepository;

	@Override
	public LocationResponse updateUserLocation(LocationRequest request,
			String username) {
		try {
			String url = "https://api.postalpincode.in/pincode/"
					+ request.getPincode();

			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.set("User-Agent", "Mozilla/5.0");
			HttpEntity<String> entity = new HttpEntity<>(headers);

			ResponseEntity<String> responseEntity = restTemplate.exchange(url,
					HttpMethod.GET, entity, String.class);
			String response = responseEntity.getBody();

			JSONArray jsonArray = new JSONArray(response);
			JSONObject obj = jsonArray.getJSONObject(0);

			if (!obj.getString("Status").equalsIgnoreCase("Success")) {
				throw new RuntimeException("Invalid Pincode");
			}

			JSONArray postOffices = obj.getJSONArray("PostOffice");

			String city = null;

			// ✅ Prefer Tosham or Sub Office if exists
			for (int i = 0; i < postOffices.length(); i++) {
				JSONObject office = postOffices.getJSONObject(i);
				String name = office.getString("Name");
				String type = office.getString("BranchType");

				if (name.equalsIgnoreCase("Tosham")
						|| type.equalsIgnoreCase("Sub Office")) {
					city = name;
					break;
				}
			}

			// fallback: first post office
			if (city == null) {
				city = postOffices.getJSONObject(0).getString("Name");
			}

			String deliverMessage = "Deliver to " + city;

			// ✅ Make variable effectively final for lambda
			final String finalCity = city;

			if (username != null && !username.equals("anonymousUser")) {
				userRepository.findByUsername(username).ifPresent(user -> {
					user.setAddress(finalCity);
					userRepository.save(user);
				});
			}

			return new LocationResponse(deliverMessage);

		} catch (Exception e) {
			throw new RuntimeException(
					"Error fetching location: " + e.getMessage());
		}
	}
}
