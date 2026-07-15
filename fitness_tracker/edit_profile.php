<?php
include('db_config.php');

if (isset($_POST['phpFunction']) && $_POST['phpFunction'] == 'editProfile') {
    editProfile();
}

// Function to edit an existing user profile
function editProfile() {
    global $conn;
    $username = $_POST['username'];
    $email = $_POST['email']; // email is unique key
    $weight = $_POST['weight'];
    $height = $_POST['height'];

    // Check if user exists
    $sql = "SELECT * FROM user WHERE email='$email'";
    $query = mysqli_query($conn, $sql);
    if (mysqli_num_rows($query) == 0) {
        echo "User not found.";
        mysqli_close($conn);
        return;
    }

    // Update user profile
    $sql1 = "UPDATE user SET username='$username', weight='$weight', height='$height' WHERE email='$email'";
    $query1 = mysqli_query($conn, $sql1);

    if (!$query1) {
        echo mysqli_error($conn);
    } else {
        echo "success";
    }
    mysqli_close($conn);
}
?>