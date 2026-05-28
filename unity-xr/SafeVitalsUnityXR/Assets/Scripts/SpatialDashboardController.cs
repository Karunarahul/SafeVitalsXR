using UnityEngine;

namespace SafeVitalsXR
{
    public class SpatialDashboardController : MonoBehaviour
    {
        [Header("Ergonomic Layout Settings")]
        [SerializeField] private float cylinderRadius = 2.2f; // High legibility radius (2.2m)
        [SerializeField] private float curvatureAngle = 40.0f; // Curve wrapping limits
        
        [Header("Floating HUD Panels")]
        [SerializeField] private Transform centerTelemetryPanel;
        [SerializeField] private Transform leftHistoryPanel;
        [SerializeField] private Transform rightDiagnosticPanel;

        private void Start()
        {
            ArrangeHolographicPanels();
        }

        /// <summary>
        /// Dynamically positions floating glass panels in an ergonomic curved arc around the main user.
        /// </summary>
        [ContextMenu("Arrange Panels")]
        public void ArrangeHolographicPanels()
        {
            if (centerTelemetryPanel != null)
            {
                PositionPanelAtAngle(centerTelemetryPanel, 0.0f);
            }

            if (leftHistoryPanel != null)
            {
                PositionPanelAtAngle(leftHistoryPanel, -curvatureAngle);
            }

            if (rightDiagnosticPanel != null)
            {
                PositionPanelAtAngle(rightDiagnosticPanel, curvatureAngle);
            }
        }

        private void PositionPanelAtAngle(Transform panel, float angleDegrees)
        {
            // Convert angle to radians
            float angleRad = angleDegrees * Mathf.Deg2Rad;

            // Calculate cylindrical spatial coordinates
            float x = Mathf.Sin(angleRad) * cylinderRadius;
            float z = Mathf.Cos(angleRad) * cylinderRadius;
            
            // Adjust panel height slightly for left/right panels for better eye ergonomics
            float heightOffset = Mathf.Approximately(angleDegrees, 0f) ? 0f : -0.1f;
            Vector3 targetPosition = new Vector3(x, heightOffset, z);

            // Position panel relative to parent anchor (assumes parent is user head position)
            panel.localPosition = targetPosition;

            // Orient panel facing inwards towards user head (origin 0,0,0)
            Vector3 lookDirection = -targetPosition.normalized;
            panel.localRotation = Quaternion.LookRotation(lookDirection, Vector3.up);
            
            Debug.Log($"[SpatialHUD] Positioned panel {panel.name} at angle: {angleDegrees}° | Coords: {targetPosition}");
        }
    }
}
