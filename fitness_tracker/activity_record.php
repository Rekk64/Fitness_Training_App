<?php
include('db_config.php');

if (isset($_POST['phpFunction'])) {
    if ($_POST['phpFunction'] == 'saveActivityRecord') {
        saveActivityRecord();
    } elseif ($_POST['phpFunction'] == 'getActivityRecords') {
        getActivityRecords();
    }
}

function saveActivityRecord() {
    global $conn;
    
    // Check required fields
    $requiredFields = ['activity_id', 'user_id', 'steps', 'distance', 'caloriesBurned', 'recordDate'];
    foreach ($requiredFields as $field) {
        if (!isset($_POST[$field])) {
            echo "Missing required field: $field";
            return;
        }
    }

    // Assign required fields
    $activity_id = $_POST['activity_id'];
    $user_id = $_POST['user_id'];
    $steps = $_POST['steps'];
    $distance = $_POST['distance'];
    $caloriesBurned = $_POST['caloriesBurned'];
    $recordDate = $_POST['recordDate'];

    // Assign optional fields with defaults
    $sets = isset($_POST['sets']) ? $_POST['sets'] : 0;
    $weight = isset($_POST['weight']) ? $_POST['weight'] : 0.0;
    $duration = isset($_POST['duration']) ? $_POST['duration'] : 0;

    // Prepare SQL
    $sql = "INSERT INTO activity_record (
        activity_id, user_id, sets, weight, duration, steps, distance, caloriesBurned, recordDate
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    $stmt = $conn->prepare($sql);
    if (!$stmt) {
        echo "Database error: Prepare failed";
        return;
    }

    // Bind parameters - notice the correct type string "iidiiidds"
    $stmt->bind_param("iidiiidds", 
        $activity_id,   
        $user_id,        
        $sets,           
        $weight,        
        $duration,       
        $steps,          
        $distance,       
        $caloriesBurned, 
        $recordDate      
    );

    if ($stmt->execute()) {
        echo "success";
    } else {
        echo "Database error: " . $stmt->error;
    }
    
    $stmt->close();
}

function getActivityRecords() {
    global $conn;
    
    if (!isset($_POST['user_id'])) {
        echo "Missing user_id";
        return;
    }
    
    $user_id = $_POST['user_id'];
    
    $sql = "SELECT ar.*, a.activity 
            FROM activity_record ar
            JOIN activity a ON ar.activity_id = a.activity_id
            WHERE ar.user_id = ?
            ORDER BY ar.recordDate DESC";
            
    $stmt = $conn->prepare($sql);
    if (!$stmt) {
        echo "Database error: Prepare failed";
        return;
    }
    
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $result = $stmt->get_result();
    
    $output = "";
    while ($row = $result->fetch_assoc()) {
        $output .= $row['activity'] . "|" . 
                  $row['sets'] . "|" . 
                  $row['weight'] . "|" . 
                  $row['caloriesBurned'] . "|" . 
                  $row['recordDate'] . "|||";
    }
    
    // Remove the last "|||" separator
    echo rtrim($output, "|||");
    
    $stmt->close();
    $conn->close();
}
?>