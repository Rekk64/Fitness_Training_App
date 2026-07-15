<?php
require_once 'db_connect.php';

// Get parameters
$phpFunction = $_GET['phpFunction'] ?? 'checkGoalStatus';
$user_id = $_GET['user_id'] ?? null;

if ($phpFunction !== 'checkGoalStatus') {
    die("error|Invalid function");
}

if (!$user_id || !is_numeric($user_id)) {
    die("error|Invalid user ID");
}

// Get user's calorie goal
$goal_query = "SELECT calorie_goal, setup_date FROM calorie_goal WHERE user_id = ?";
$stmt = $conn->prepare($goal_query);
$stmt->bind_param("i", $user_id);
$stmt->execute();
$goal_result = $stmt->get_result();

if ($goal_result->num_rows > 0) {
    $goal_data = $goal_result->fetch_assoc();
    
    // Get today's burned calories
    $current_date = date('Y-m-d');
    $activity_query = "SELECT SUM(caloriesBurned) as total_calories 
                      FROM activity_record 
                      WHERE user_id = ? AND DATE(recordDate) = ?";
    $stmt = $conn->prepare($activity_query);
    $stmt->bind_param("is", $user_id, $current_date);
    $stmt->execute();
    $activity_result = $stmt->get_result();
    $activity_data = $activity_result->fetch_assoc();
    
    $total_burned = $activity_data['total_calories'] ?? 0;
    $goal = $goal_data['calorie_goal'];
    $goal_achieved = ($total_burned >= $goal);
    $remaining = max($goal - $total_burned, 0);
    
    // Return comprehensive response
    echo "success|$goal|$total_burned|" . ($goal_achieved ? '1' : '0') . 
         "|{$goal_data['setup_date']}|$user_id|$remaining";
} else {
    echo "error|No calorie goal set for this user";
}
?>