<?php
$server="localhost";
$username="root";
$password="";
$dbname="tracking_app";
$conn=new mysqli($server,$username,$password,$dbname);

if(!$conn){
    echo "Connection Failed";
}

?>