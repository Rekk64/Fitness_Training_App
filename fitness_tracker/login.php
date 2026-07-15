<?php
include ('db_config.php');

if (isset($_POST['phpFunction']) && $_POST['phpFunction'] == 'loginUser') {
    loginUser();
}

function loginUser() {
    global $conn;
    $email = mysqli_real_escape_string($conn, $_POST['email']);
    $password = md5($_POST['password']);

   $sql = "SELECT id, username, email, password, weight, height FROM user WHERE email='$email' AND password='$password'";
    $result = mysqli_query($conn, $sql);
    
    if (mysqli_num_rows($result) == 1) {
        $user = mysqli_fetch_assoc($result);
        // Format: username|email|password|weight|height
        echo implode("|", [
            $user['id'],
            $user['username'],
            $user['email'],
            $user['password'],
            $user['weight'],
            $user['height']
        ]);
    } else {
        echo "failed";
    }
}
?>
