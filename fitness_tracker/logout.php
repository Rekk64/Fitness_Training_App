<?php
include('db_config.php');

if (isset($_POST['phpFunction']) && $_POST['phpFunction'] == 'logoutUser') {
    logoutUser();
}

function logoutUser() {
    session_start();
    session_unset();
    session_destroy();
    echo "logout successful";
}
?>