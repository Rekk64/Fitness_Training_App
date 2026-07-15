<?php
include ('db_config.php');

if(isset($_POST['phpFunction']) && $_POST['phpFunction'] =='createUser'){
    createUser();
}

// Function to create a new user
function createUser(){
    global $conn;
    $username=$_POST['username'];
    $email=$_POST['email'];
    $password=$_POST['password'];
    $password=md5($password);
    $weight=$_POST['weight'];
    $height=$_POST['height'];
   
    $sql="SELECT * FROM user where email='$email'";
    $query=mysqli_query($conn,$sql);
    if(mysqli_num_rows($query)>0){
        echo "This email already registered.";
        return;
    }
    $sql1="INSERT INTO user(username,email,password,weight,height,registration_date)values('$username','$email','$password','$weight','$height',NOW())";
    $query1=mysqli_query($conn,$sql1);
 
    if(!$query1){
        echo mysqli_error($conn);
    }
    else{
       echo "true";
    }
   mysqli_close($conn);
}
?>
