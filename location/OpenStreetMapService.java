package de.elbtalgenuss.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OpenStreetMapService {

	/**
	 * Retrieves the latitude and longitude coordinates for the specified address.
	 *
	 * @param street      the name of the street
	 * @param houseNumber the house number
	 * @param zipCode     the postal code
	 * @return an array containing the latitude and longitude as {@code [latitude, longitude]}
	 * @throws RuntimeException if coordinates are not found or if an error occurs during the API call
	 */
	public double[] getCoordinates(String street, String houseNumber, String zipCode) {
		String url = String.format(
			"https://nominatim.openstreetmap.org/search?street=%s&postalcode=%s&format=json&addressdetails=1",
			houseNumber + " " + street, zipCode
		);

		RestTemplate restTemplate = new RestTemplate();
		String response;

		try {
			response = restTemplate.getForObject(url, String.class);
		} catch (Exception e) {
			throw new RuntimeException("Error connecting to OpenStreetMap: " + e.getMessage(), e);
		}

		if (response != null) {
			try {
				ObjectMapper objectMapper = new ObjectMapper();
				JsonNode rootNode = objectMapper.readTree(response);

				if (rootNode.isArray() && rootNode.size() == 0) {
					throw new RuntimeException("Coordinates not found for the given address");
				}

				if (rootNode.isArray() && rootNode.size() > 0) {
					JsonNode locationNode = rootNode.get(0);
					double lat = locationNode.get("lat").asDouble();
					double lon = locationNode.get("lon").asDouble();
					return new double[]{lat, lon};
				}
			} catch (Exception e) {
				throw new RuntimeException("Error parsing JSON response: " + e.getMessage(), e);
			}
		}

		throw new RuntimeException("Coordinates not found for the given address");
	}

}
