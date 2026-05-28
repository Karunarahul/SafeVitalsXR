import time
from typing import Dict, Any

class FHIRTransformer:
    @staticmethod
    def transform_vital_to_fhir_observation(vital_data: Dict[str, Any], patient_id: str, device_id: str) -> Dict[str, Any]:
        """
        Transforms a Convex vitals document into a standard HL7 FHIR Observation resource.
        """
        timestamp_iso = time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime(vital_data.get("timestamp", time.time() * 1000) / 1000.0))
        
        return {
            "resourceType": "Observation",
            "id": f"obs-{vital_data.get('_id', 'temp')}",
            "status": "final",
            "category": [
                {
                    "coding": [
                        {
                            "system": "http://terminology.hl7.org/CodeSystem/observation-category",
                            "code": "vital-signs",
                            "display": "Vital Signs"
                        }
                    ]
                }
            ],
            "code": {
                "coding": [
                    {
                        "system": "http://loinc.org",
                        "code": "8867-4",
                        "display": "Heart rate"
                    }
                ],
                "text": "Heart Rate"
            },
            "subject": {
                "reference": f"Patient/{patient_id}"
            },
            "device": {
                "reference": f"Device/{device_id}"
            },
            "effectiveDateTime": timestamp_iso,
            "valueQuantity": {
                "value": vital_data.get("heartRate"),
                "unit": "beats/minute",
                "system": "http://unitsofmeasure.org",
                "code": "/min"
            },
            "component": [
                {
                    "code": {
                        "coding": [
                            {
                                "system": "http://loinc.org",
                                "code": "2708-6",
                                "display": "Oxygen saturation in Arterial blood by Pulse oximetry"
                            }
                        ]
                    },
                    "valueQuantity": {
                        "value": vital_data.get("spo2"),
                        "unit": "%",
                        "system": "http://unitsofmeasure.org",
                        "code": "%"
                    }
                },
                {
                    "code": {
                        "coding": [
                            {
                                "system": "http://loinc.org",
                                "code": "8310-5",
                                "display": "Body temperature"
                            }
                        ]
                    },
                    "valueQuantity": {
                        "value": vital_data.get("temperature"),
                        "unit": "C",
                        "system": "http://unitsofmeasure.org",
                        "code": "Cel"
                    }
                }
            ]
        }

    @staticmethod
    def transform_device_to_fhir_device(device_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Transforms a Convex device record into a FHIR Device resource.
        """
        return {
            "resourceType": "Device",
            "id": f"dev-{device_data.get('deviceUuid')}",
            "identifier": [
                {
                    "system": "http://hospital-device-registry.org/uuids",
                    "value": device_data.get("deviceUuid")
                }
            ],
            "status": "active" if device_data.get("connectionStatus") == "online" else "inactive",
            "name": [
                {
                    "name": device_data.get("deviceName"),
                    "type": "user-friendly-name"
                }
            ],
            "modelNumber": device_data.get("hardwareRevision"),
            "version": [
                {
                    "value": device_data.get("firmwareVersion")
                }
            ]
        }
