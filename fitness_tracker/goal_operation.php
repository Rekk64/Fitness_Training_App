<?php
require ('db_config.php');

// Get the function to execute
$phpFunction = $_REQUEST['phpFunction'] ?? '';

// Common validation function
function validateUserId($user_id) {
    if (!$user_id || !is_numeric($user_id)) {
        echo "error|Invalid user ID";
        exit();
    }
}

function getBurnedCalories($conn, $user_id) {
    $stmt = $conn->prepare("SELECT SUM(caloriesBurned) as total FROM activity_record WHERE user_id = ? AND DATE(recordDate) = CURDATE()");
    $stmt->bind_param("i", $user_id);
    $stmt->execute();
    $result = $stmt->get_result();
    return $result->num_rows > 0 ? $result->fetch_assoc()['total'] : 0;
}

switch ($phpFunction) {
    case 'setGoal':
        $user_id = $_POST['user_id'] ?? null;
        $calorie = $_POST['calorie'] ?? null;
        $setup_date = $_POST['setup_date'] ?? date('Y-m-d');
        
        validateUserId($user_id);
        
        if (!$calorie || !is_numeric($calorie)) {
            echo "error|Invalid calorie value";
            exit();
        }
        
        $stmt = $conn->prepare("INSERT INTO calorie_goal (user_id, calorie, setup_date) VALUES (?, ?, ?)");
        $stmt->bind_param("ids", $user_id, $calorie, $setup_date);
        
        if ($stmt->execute()) {
            echo "success";
        } else {
            echo "error|Failed to set goal";
        }
        break;
        
    case 'updateGoal':
        $user_id = $_POST['user_id'] ?? null;
        $calorie = $_POST['calorie'] ?? null;
        $setup_date = $_POST['setup_date'] ?? date('Y-m-d');
        
        validateUserId($user_id);
        
        if (!$calorie || !is_numeric($calorie)) {
            echo "error|Invalid calorie value";
            exit();
        }
        
        $stmt = $conn->prepare("UPDATE calorie_goal SET calorie = ?, setup_date = ? WHERE user_id = ?");
        $stmt->bind_param("dsi", $calorie, $setup_date, $user_id);
        
        if ($stmt->execute()) {
            echo "success";
        } else {
            echo "error|Failed to update goal";
        }
        break;
        
    case 'getCurrentGoal':
        $user_id = $_GET['user_id'] ?? null;
        validateUserId($user_id);
        
        $stmt = $conn->prepare("SELECT calorie, setup_date FROM calorie_goal WHERE user_id = ? ORDER BY setup_date DESC LIMIT 1");
        $stmt->bind_param("i", $user_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        if ($result->num_rows > 0) {
            $data = $result->fetch_assoc();
            $burned = getBurnedCalories($conn, $user_id);
            $achieved = $burned >= $data['calorie'] ? 1 : 0;
            
            echo implode("|", [
                $data['calorie'],
                $burned,
                $achieved,
                $data['setup_date'],
                $user_id
            ]);
        } else {
            echo "error|No goal set for this user";
        }
        break;
        
    case 'checkGoalStatus':
        $user_id = $_GET['user_id'] ?? null;
        validateUserId($user_id);
        
        $stmt = $conn->prepare("SELECT COUNT(*) as count FROM calorie_goal WHERE user_id = ?");
        $stmt->bind_param("i", $user_id);
        $stmt->execute();
        $result = $stmt->get_result();
        
        echo $result->fetch_assoc()['count'] > 0 ? "true" : "false";
        break;
        
    default:
        echo "error|Invalid function";
        break;
}
?>