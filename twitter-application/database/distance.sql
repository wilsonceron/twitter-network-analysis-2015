CREATE OR REPLACE FUNCTION  getDistance(lat1 float, lon1 float, lat2 float, lon2 float) RETURNS float
  AS $$
DECLARE
 R    integer;
 dlat float;
 dlon float;
 a    float;
 c    float;
 d    float;

BEGIN
  R = 6371; -- Radius of the earth in km
  dLat = radians(lat2-lat1);  -- radians below
  dLon = radians(lon2-lon1);
  a =  (sin(dLat/2) * sin(dLat/2) +  cos(radians(lat1)) * cos(radians(lat2)) *  sin(dLon/2) *sin(dLon/2)) ;
  c =  (2 * atan2(sqrt(a),sqrt(1-a)));
  d = R * c*1000; -- Distance in m

   RETURN d;
END;
$$ LANGUAGE plpgsql STRICT;

-- Haversine formula
